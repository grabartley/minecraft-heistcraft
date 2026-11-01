package com.grahambartley.moredoors.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SiteRingTest {

  private static final AuditCell STONE = Sketch.cell("minecraft:stone");
  private static final AuditCell LAVA = Sketch.cell("minecraft:lava");
  private static final int ROOF = 10;

  private static AuditGrid column(final AuditCell floor) {
    final AuditGrid grid = new AuditGrid(0, 0, 0, 0, ROOF + 2, 0);
    grid.put(0, 2, 0, floor);
    grid.put(0, ROOF, 0, STONE);
    grid.put(0, ROOF - 1, 0, STONE);
    return grid;
  }

  @Test
  @DisplayName("open sky stands on the highest block")
  void standsOnTheTop() {
    assertEquals(ROOF + 1, SiteRing.around(column(STONE), OptionalInt.empty()).getFirst()[1]);
  }

  @Test
  @DisplayName("under a roof the walk starts on the floor, not on the roof")
  void standsUnderTheRoof() {
    assertEquals(3, SiteRing.around(column(STONE), OptionalInt.of(ROOF)).getFirst()[1]);
  }

  @Test
  @DisplayName("a column that ends in lava gives nowhere to stand")
  void lavaGivesNoSpot() {
    assertTrue(SiteRing.around(column(LAVA), OptionalInt.of(ROOF)).isEmpty());
  }
}
