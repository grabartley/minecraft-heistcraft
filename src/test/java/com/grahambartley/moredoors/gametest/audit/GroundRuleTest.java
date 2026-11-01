package com.grahambartley.moredoors.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GroundRuleTest {

  private static final AuditCell LOWER =
      Sketch.cell("minecraft:oak_door", "facing", "north", "half", "lower", "open", "false");

  @Test
  @DisplayName("a door with terrain over its front step is buried")
  void buriedDoorFails() {
    final AuditSite site =
        new Sketch()
            .use('d', LOWER)
            .layer(0, "###", "###", "###")
            .layer(1, " # ", " d ", " . ")
            .site();
    GroundRule.check(site);
    assertEquals(List.of(AuditRule.SITE_BURIED_DOOR), Sketch.rules(site));
  }

  @Test
  @DisplayName("a door with no ground under one side is in mid air")
  void aDoorInMidAirFails() {
    final AuditSite site =
        new Sketch()
            .use('d', LOWER)
            .layer(0, "   ", " # ", "   ")
            .layer(6, "   ", " d ", "   ")
            .site();
    GroundRule.check(site);
    assertEquals(List.of(AuditRule.SITE_DOOR_IN_AIR), Sketch.rules(site));
  }

  @Test
  @DisplayName("a door with floor on both sides passes")
  void aGoodDoorPasses() {
    final AuditSite site =
        new Sketch()
            .use('d', LOWER)
            .layer(0, "###", "###", "###")
            .layer(1, " . ", " d ", " . ")
            .site();
    GroundRule.check(site);
    assertTrue(site.faults().isEmpty());
  }
}
