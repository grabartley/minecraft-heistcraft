package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PaintingScrollTest {

  private static final int TILE = 16;

  private static int firstTile(final int origin) {
    return origin % TILE;
  }

  @ParameterizedTest(name = "tile {0} at origin {1} shows column {2}")
  @CsvSource({
    "0, 0, 0",
    "16, 0, 16",
    "496, 0, 496",
    "512, 0, 0",
    "-16, 0, 496",
    "0, 100, 412",
    "4, -100, 104",
    "-12, -1100, 64"
  })
  void columnFollowsTheOriginAndWraps(final int tileX, final int originX, final int expected) {
    assertEquals(expected, PaintingScroll.u(tileX, originX));
  }

  @ParameterizedTest(name = "tile {0} at origin {1} shows row {2}")
  @CsvSource({"0, 0, 0", "240, 0, 240", "256, 0, 0", "-16, 0, 240", "0, 56, 200", "8, -600, 96"})
  void rowFollowsTheOriginAndWraps(final int tileY, final int originY, final int expected) {
    assertEquals(expected, PaintingScroll.v(tileY, originY));
  }

  @ParameterizedTest(name = "panning by {0}")
  @CsvSource({"1", "7", "-13", "-512", "1024"})
  void aPointOnThePaintingStaysStillOnTheTab(final int pan) {
    final int before = PaintingScroll.u(32, 100);
    assertEquals(before, PaintingScroll.u(32 + pan, 100 + pan));
  }

  @ParameterizedTest(name = "origin {0}")
  @CsvSource({"0", "5", "-5", "117", "-3000", "2011"})
  void everyTileLandsWholeOnThePaintingSoNoneCrossesTheSeam(final int origin) {
    for (int column = -1; column <= 15; column++) {
      final int u = PaintingScroll.u(firstTile(origin) + TILE * column, origin);
      assertEquals(0, u % TILE);
      assertTrue(u + TILE <= PaintingScroll.WIDTH);
    }
  }

  @Test
  void aRowOfTilesShowsNoRepeat() {
    final Set<Integer> columns = new HashSet<>();
    for (int column = -1; column <= 15; column++) {
      columns.add(PaintingScroll.u(firstTile(37) + TILE * column, 37));
    }
    assertEquals(17, columns.size());
  }
}
