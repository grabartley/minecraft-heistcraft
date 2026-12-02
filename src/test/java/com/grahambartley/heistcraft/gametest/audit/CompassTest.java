package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CompassTest {

  @ParameterizedTest
  @CsvSource({"north,1,east", "north,-1,west", "west,1,north", "south,2,north", "up,1,up"})
  void turnsClockwise(final String from, final int quarters, final String to) {
    assertEquals(to, Compass.turned(from, quarters));
  }

  @ParameterizedTest
  @CsvSource({"north,south", "east,west", "up,down", "down,up"})
  void opposites(final String one, final String two) {
    assertEquals(two, Compass.opposite(one));
  }

  @ParameterizedTest
  @CsvSource({
    "north,0,0,-1",
    "south,0,0,1",
    "east,1,0,0",
    "west,-1,0,0",
    "up,0,1,0",
    "down,0,-1,0"
  })
  void steps(final String direction, final int dx, final int dy, final int dz) {
    assertEquals(dx, Compass.dx(direction));
    assertEquals(dy, Compass.dy(direction));
    assertEquals(dz, Compass.dz(direction));
  }

  @Test
  void upAndDownAreNotFlat() {
    assertTrue(Compass.isFlat("west"));
    assertFalse(Compass.isFlat("up"));
  }
}
