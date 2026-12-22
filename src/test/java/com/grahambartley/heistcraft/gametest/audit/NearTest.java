package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NearTest {

  private static final Near SPOT = new Near(10, 5, -3, 2, 3, 1);

  @ParameterizedTest(name = "{0},{1},{2} is near: {3}")
  @DisplayName("a cell is near when it is within reach across, below and above")
  @CsvSource({
    "10, 5, -3, true",
    "12, 5, -3, true",
    "13, 5, -3, false",
    "10, 5, -5, true",
    "10, 5, -6, false",
    "12, 5, -5, true",
    "12, 5, -6, false",
    "10, 2, -3, true",
    "10, 1, -3, false",
    "10, 6, -3, true",
    "10, 7, -3, false"
  })
  void nearMatchesTheMap(final int x, final int y, final int z, final boolean near) {
    final WalkMap map = new WalkMap();
    map.stoodIn(x, y, z);

    assertEquals(near, SPOT.holds(WalkMap.key(x, y, z)));
    assertEquals(near, SPOT.reachedBy(map));
  }
}
