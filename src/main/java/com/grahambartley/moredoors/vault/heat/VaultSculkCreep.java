package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.vault.VaultEvents;
import com.grahambartley.moredoors.vault.failsafe.FailsafeCells;
import com.grahambartley.moredoors.vault.failsafe.VaultRestoration;
import com.grahambartley.moredoors.vault.seal.VaultBlocks;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.Comparator;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

public final class VaultSculkCreep {

  private static final int LONGEST_WALK = 40;
  private static final int SENSOR_EVERY = 4;

  private VaultSculkCreep() {}

  public static void register() {
    VaultEvents.ARMED.register(VaultRestoration::afterRearm);
  }

  public static void grow(final ServerWorld world, final BlockPos noise) {
    VaultSites.of(world)
        .at(noise)
        .filter(site -> !site.run().retired())
        .ifPresent(
            site ->
                site.fixtures(VaultFixture.CATALYST).stream()
                    .min(Comparator.comparingDouble(pos -> pos.getSquaredDistance(noise)))
                    .ifPresent(catalyst -> creep(world, site, catalyst, noise)));
  }

  private static void creep(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos catalyst,
      final BlockPos noise) {
    BlockPos at = catalyst;
    for (int step = 0; step < LONGEST_WALK; step++) {
      final int[] next = CreepPath.stepToward(at.getX(), at.getZ(), noise.getX(), noise.getZ());
      if (next[0] == at.getX() && next[1] == at.getZ()) {
        return;
      }
      at = new BlockPos(next[0], catalyst.getY(), next[1]);
      final BlockState floor = world.getBlockState(at);
      if (floor.isIn(VaultBlocks.CREEP_FLOORS) && !site.warded(at)) {
        cover(world, site, at, floor);
        return;
      }
      if (!floor.isOf(Blocks.SCULK)) {
        return;
      }
    }
  }

  private static void cover(
      final ServerWorld world, final VaultSite site, final BlockPos at, final BlockState floor) {
    FailsafeCells.of(world).addFloor(site.key(), at, floor);
    world.setBlockState(at, Blocks.SCULK.getDefaultState());
    world.playSound(null, at, SoundEvents.BLOCK_SCULK_SPREAD, SoundCategory.BLOCKS, 1.0f, 1.0f);
    final BlockPos above = at.up();
    if (world.isAir(above) && (at.getX() + at.getZ()) % SENSOR_EVERY == 0) {
      FailsafeCells.of(world).addFloor(site.key(), above, world.getBlockState(above));
      world.setBlockState(above, Blocks.SCULK_SENSOR.getDefaultState());
    }
  }
}
