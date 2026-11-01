package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.heat.VaultHeat;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.Optional;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class VaultBells {

  private static final float BELL_VOLUME = 2.0f;

  private VaultBells() {}

  public static boolean isCut(final ServerWorld world, final BlockPos bell) {
    return bellSite(world, bell).filter(site -> site.run().cutBells().contains(bell)).isPresent();
  }

  public static void rung(final ServerWorld world, final BlockPos bell) {
    bellSite(world, bell).ifPresent(site -> VaultHeat.raiseToBand(world, site, HeatBand.ALARM));
  }

  public static void ringAll(final ServerWorld world, final VaultSite site) {
    for (final BlockPos pos : site.fixtures(VaultFixture.BELL)) {
      if (!site.run().cutBells().contains(pos)
          && world.isChunkLoaded(pos)
          && world.getBlockEntity(pos) instanceof BellBlockEntity bell) {
        bell.activate(Direction.NORTH);
        world.playSound(
            null, pos, SoundEvents.BLOCK_BELL_USE, SoundCategory.BLOCKS, BELL_VOLUME, 1.0f);
      }
    }
  }

  private static Optional<VaultSite> bellSite(final ServerWorld world, final BlockPos bell) {
    return VaultSites.of(world)
        .at(bell)
        .filter(site -> !site.run().retired() && site.fixtures(VaultFixture.BELL).contains(bell));
  }
}
