package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorRuleTest {

  private static final String ROCK = "#######";
  private static final AuditCell LOWER =
      Sketch.cell("minecraft:oak_door", "facing", "north", "half", "lower", "open", "false");
  private static final AuditCell UPPER =
      Sketch.cell("minecraft:oak_door", "facing", "north", "half", "upper", "open", "false");

  private static Sketch rooms(final String row1, final String row2, final String row3) {
    return new Sketch()
        .use('d', LOWER)
        .use('u', UPPER)
        .layer(0, ROCK, ROCK, ROCK, ROCK, ROCK)
        .layer(1, ROCK, "#.....#", row1, "#.....#", ROCK)
        .layer(2, ROCK, "#.....#", row2, "#.....#", ROCK)
        .layer(3, ROCK, "#.....#", row3, "#.....#", ROCK)
        .layer(4, ROCK, ROCK, ROCK, ROCK, ROCK);
  }

  @Test
  @DisplayName("a door in a full wall between two rooms passes")
  void aProperDoorPasses() {
    final AuditSite site = rooms("###d###", "###u###", ROCK).site();
    DoorRule.check(site);
    assertTrue(site.faults().isEmpty(), () -> site.faults().toString());
  }

  @Test
  @DisplayName("a cell left open beside a leaf is a gap")
  void aGapBesideALeafFails() {
    final AuditSite site = rooms("##.d###", "##.u###", ROCK).site();
    DoorRule.check(site);
    assertTrue(Sketch.rules(site).contains(AuditRule.DOOR_GAP));
    assertTrue(Sketch.rules(site).contains(AuditRule.DOOR_SAME_SPACE));
  }

  @Test
  @DisplayName("two leaves with a cell between them are a gap, the Bank front door fault")
  void aCellBetweenLeavesFails() {
    final AuditSite site = rooms("##d.d##", "##u.u##", ROCK).site();
    DoorRule.check(site);
    assertTrue(Sketch.rules(site).contains(AuditRule.DOOR_GAP));
  }

  @Test
  @DisplayName("an opening taller than the door is a hole")
  void aHoleOverALeafFails() {
    final AuditSite site = rooms("###d###", "###u###", "###.###").site();
    DoorRule.check(site);
    assertEquals(3, site.faults().getFirst().y());
    assertTrue(Sketch.rules(site).contains(AuditRule.DOOR_HOLE));
  }

  @Test
  @DisplayName("a door with a wall behind it opens into a wall")
  void aDoorIntoAWallFails() {
    final AuditSite site =
        rooms("###d###", "###u###", ROCK)
            .layer(1, ROCK, "#..#..#")
            .layer(2, ROCK, "#..#..#")
            .site();
    DoorRule.check(site);
    assertEquals(List.of(AuditRule.DOOR_INTO_WALL), Sketch.rules(site));
  }

  @Test
  @DisplayName("a sealed door that swings into a wall is a fault")
  void aSealedDoorNeedsItsSwing() {
    final AuditSite site =
        rooms(ROCK, ROCK, ROCK)
            .layer(1, ROCK, "###.###", "###.###", "#######")
            .sealed(new SealedOpening(3, 1, 2, "south", 2, 2))
            .site();
    DoorRule.check(site);
    assertEquals(List.of(AuditRule.DOOR_INTO_WALL), Sketch.rules(site));
  }
}
