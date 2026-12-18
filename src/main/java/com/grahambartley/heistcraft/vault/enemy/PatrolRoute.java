package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public final class PatrolRoute {

  private static final Comparator<BlockPos> STABLE =
      Comparator.comparingInt(BlockPos::getX)
          .thenComparingInt(BlockPos::getY)
          .thenComparingInt(BlockPos::getZ);

  private PatrolRoute() {}

  public static List<BlockPos> of(final VaultSite site) {
    return RouteTour.order(
        site.fixtures(VaultFixture.ROUTE),
        STABLE,
        (from, to) -> (double) from.getSquaredDistance(to));
  }
}
