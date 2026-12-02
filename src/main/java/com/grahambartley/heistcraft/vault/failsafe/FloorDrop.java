package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class FloorDrop {

  private static final int SECONDS_PER_SECTION = 3;
  private static final int SECTION_REACH = 1;
  private static final int WORLD_EVENT_BLOCK_BROKEN = 2001;
  private static final int TELL_PARTICLES = 12;
  private static final float CREAK_PITCH = 0.6f;

  private FloorDrop() {}

  public static void run(final ServerWorld world, final VaultSite site) {
    final BlockPos wayOut =
        site.wards().isEmpty()
            ? site.entrance()
            : VaultExits.wayOutOf(site, site.wards().getFirst());
    final List<BlockPos> sections =
        site.fixtures(VaultFixture.DROP_FLOOR).stream()
            .filter(site::warded)
            .sorted(
                Comparator.<BlockPos>comparingDouble(pos -> FillSweep.reach(pos, wayOut))
                    .reversed())
            .toList();
    final int stage = site.run().failsafeStage();
    final long seconds = site.run().failsafeProgress();
    if (stage >= sections.size()) {
      return;
    }
    final BlockPos floor = floorOf(world, sections.get(stage));
    final boolean falls = seconds >= SECONDS_PER_SECTION - 1L;
    if (falls) {
      fall(world, site, floor);
    } else {
      tell(world, floor);
    }
    VaultSites.of(world)
        .updateRun(
            site.key(),
            run ->
                run.withFailsafe(
                    run.failsafeAtTick(), falls ? stage + 1 : stage, falls ? 0L : seconds + 1L));
  }

  public static void restoreIn(
      final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    FailsafeCells.of(world)
        .takeFloorsIn(site.key(), chunk)
        .forEach((pos, state) -> world.setBlockState(pos, state));
  }

  private static BlockPos floorOf(final ServerWorld world, final BlockPos marker) {
    return world.getBlockState(marker).isAir() ? marker.down() : marker;
  }

  private static void tell(final ServerWorld world, final BlockPos floor) {
    world.spawnParticles(
        new BlockStateParticleEffect(ParticleTypes.BLOCK, world.getBlockState(floor)),
        floor.getX() + 0.5,
        floor.getY() + 1.1,
        floor.getZ() + 0.5,
        TELL_PARTICLES,
        1.0,
        0.1,
        1.0,
        0.0);
    world.playSound(
        null, floor, SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.BLOCKS, 1.0f, CREAK_PITCH);
  }

  private static void fall(final ServerWorld world, final VaultSite site, final BlockPos floor) {
    for (final BlockPos pos :
        BlockPos.iterate(
            floor.add(-SECTION_REACH, 0, -SECTION_REACH),
            floor.add(SECTION_REACH, 0, SECTION_REACH))) {
      final BlockState state = world.getBlockState(pos);
      if (!state.isAir()
          && !SealedDoors.isSealed(state)
          && site.warded(pos)
          && !VaultExits.keptClear(site, pos)
          && world.getBlockEntity(pos) == null) {
        FailsafeCells.of(world).addFloor(site.key(), pos.toImmutable(), state);
        world.syncWorldEvent(WORLD_EVENT_BLOCK_BROKEN, pos, Block.getRawIdFromState(state));
        world.setBlockState(pos, Blocks.AIR.getDefaultState());
      }
    }
  }
}
