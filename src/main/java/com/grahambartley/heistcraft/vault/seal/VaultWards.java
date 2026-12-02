package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.vault.site.VaultExits;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultWards {

  private VaultWards() {}

  public static boolean bars(
      final LivingEntity entity, final double x, final double y, final double z) {
    if (!(entity.getWorld() instanceof ServerWorld world) || isExempt(entity)) {
      return false;
    }
    final VaultSites sites = VaultSites.of(world);
    if (sites.isEmpty()) {
      return false;
    }
    final BlockPos target = BlockPos.ofFloored(x, y, z);
    return (sites.warded(target) || sites.warded(landingBelow(world, target)))
        && !sites.warded(entity.getBlockPos());
  }

  private static BlockPos landingBelow(final ServerWorld world, final BlockPos target) {
    BlockPos landing = target;
    while (landing.getY() > world.getBottomY()
        && !world.getBlockState(landing.down()).blocksMovement()) {
      landing = landing.down();
    }
    return landing;
  }

  public static boolean isExempt(final LivingEntity entity) {
    return entity instanceof PlayerEntity player && (player.isCreative() || player.isSpectator());
  }

  public static boolean holdsFluid(
      final ServerWorld world, final BlockPos from, final BlockPos to, final boolean lava) {
    final VaultSites sites = VaultSites.of(world);
    if (!sites.warded(from)) {
      return false;
    }
    return !sites.warded(to) || (lava && keepsWayOutClear(sites, to));
  }

  private static boolean keepsWayOutClear(final VaultSites sites, final BlockPos pos) {
    return sites
        .at(pos)
        .filter(site -> site.run().failsafeRunning() && VaultExits.keptClear(site, pos))
        .isPresent();
  }
}
