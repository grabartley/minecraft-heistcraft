package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PatrolRouteTest {

  private static final VaultSite SITE =
      VaultSite.fresh(
          new ChunkPos(0, 0),
          VaultTypes.BANK,
          new BlockBox(0, 0, 0, 40, 10, 40),
          List.of(),
          BlockPos.ORIGIN);

  private static VaultSite withStops(final BlockPos... stops) {
    VaultSite site = SITE;
    for (final BlockPos stop : stops) {
      site = site.withFixture(VaultFixture.ROUTE, stop);
    }
    return site;
  }

  @Test
  @DisplayName("the route walks from the lowest stop to the nearest unvisited one")
  void walksNearestFirst() {
    final BlockPos a = new BlockPos(1, 1, 1);
    final BlockPos b = new BlockPos(3, 1, 1);
    final BlockPos c = new BlockPos(20, 1, 1);
    final BlockPos d = new BlockPos(4, 1, 1);
    assertEquals(List.of(a, b, d, c), PatrolRoute.of(withStops(c, d, a, b)));
  }

  @Test
  @DisplayName("the route does not depend on the order the stops were found")
  void stableOrder() {
    final BlockPos a = new BlockPos(5, 1, 9);
    final BlockPos b = new BlockPos(2, 1, 3);
    final BlockPos c = new BlockPos(8, 1, 1);
    assertEquals(PatrolRoute.of(withStops(a, b, c)), PatrolRoute.of(withStops(c, a, b)));
  }

  @Test
  @DisplayName("a site with no route stops has no patrol")
  void noStops() {
    assertEquals(List.of(), PatrolRoute.of(SITE));
  }
}
