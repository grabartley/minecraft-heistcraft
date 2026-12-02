package com.grahambartley.heistcraft.tools.structures.template;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FixtureTest {

  @Test
  void atHasOnlyAKindAndAPosition() {
    assertEquals(
        new Fixture("lamp", new Pos(1, 2, 3), null, null, 0, 0),
        Fixture.at("lamp", new Pos(1, 2, 3)));
  }

  @Test
  void movedKeepsEverythingButThePosition() {
    final Fixture seed = new Fixture("door_seed", new Pos(0, 0, 0), "east", "iron", 3, 4);
    assertEquals(
        new Fixture("door_seed", new Pos(1, 1, 1), "east", "iron", 3, 4),
        seed.moved(new Pos(1, 1, 1)));
  }
}
