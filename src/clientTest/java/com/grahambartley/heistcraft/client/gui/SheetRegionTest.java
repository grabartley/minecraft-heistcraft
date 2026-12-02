package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SheetRegionTest {

  @ParameterizedTest
  @CsvSource({"-1, 0, 4, 4", "0, -1, 4, 4", "0, 0, 0, 4", "0, 0, 4, 0", "0, 0, -4, 4"})
  @DisplayName("a region that cannot be sampled is refused")
  void rejectsARegionThatCannotBeSampled(
      final int x, final int y, final int width, final int height) {
    assertThrows(IllegalArgumentException.class, () -> new SheetRegion(x, y, width, height));
  }

  @Test
  @DisplayName("a region reports its far edges")
  void reportsItsFarEdges() {
    final SheetRegion region = new SheetRegion(10, 20, 30, 40);

    assertEquals(40, region.right());
    assertEquals(60, region.bottom());
  }

  @Test
  @DisplayName("regions that share a pixel overlap")
  void regionsThatShareAPixelOverlap() {
    assertTrue(new SheetRegion(0, 0, 10, 10).overlaps(new SheetRegion(9, 9, 10, 10)));
  }

  @Test
  @DisplayName("regions that meet on an edge do not overlap")
  void regionsThatMeetOnAnEdgeDoNotOverlap() {
    assertFalse(new SheetRegion(0, 0, 10, 10).overlaps(new SheetRegion(10, 0, 10, 10)));
    assertFalse(new SheetRegion(0, 0, 10, 10).overlaps(new SheetRegion(0, 10, 10, 10)));
  }
}
