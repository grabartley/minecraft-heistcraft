package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class LockpickingSheetTest {

  @Test
  void theSheetShipsAtTheSizeItsRegionsAreCutFrom() throws IOException {
    final BufferedImage sheet = read();

    assertEquals(LockpickingSheet.SHEET_SIZE, sheet.getWidth());
    assertEquals(LockpickingSheet.SHEET_SIZE, sheet.getHeight());
  }

  @Test
  void everyRegionFallsInsideTheSheet() {
    for (final SheetRegion region : LockpickingSheet.REGIONS) {
      assertTrue(
          region.right() <= LockpickingSheet.SHEET_SIZE
              && region.bottom() <= LockpickingSheet.SHEET_SIZE,
          "region " + region + " runs off the sheet");
    }
  }

  @Test
  void noTwoRegionsShareAPixel() {
    for (int first = 0; first < LockpickingSheet.REGIONS.size(); first++) {
      for (int second = first + 1; second < LockpickingSheet.REGIONS.size(); second++) {
        final SheetRegion left = LockpickingSheet.REGIONS.get(first);
        final SheetRegion right = LockpickingSheet.REGIONS.get(second);
        assertFalse(left.overlaps(right), left + " overlaps " + right);
      }
    }
  }

  @Test
  void everyRegionIsShadedRatherThanAFlatFill() throws IOException {
    final BufferedImage sheet = read();
    for (final SheetRegion region : LockpickingSheet.REGIONS) {
      final Set<Integer> tones = new HashSet<>();
      for (int y = region.y(); y < region.bottom(); y++) {
        for (int x = region.x(); x < region.right(); x++) {
          final int pixel = sheet.getRGB(x, y);
          if ((pixel >>> 24) > 0) {
            tones.add(pixel);
          }
        }
      }
      assertTrue(
          tones.size() >= 3, "region " + region + " carries only " + tones.size() + " tones");
    }
  }

  @Test
  void tierFramesRankTheMetalsTheWayPickingDoes() throws IOException {
    final BufferedImage sheet = read();

    assertEquals(1, notches(sheet, LockpickingSheet.GOLD_FRAME));
    assertEquals(2, notches(sheet, LockpickingSheet.COPPER_FRAME));
    assertEquals(3, notches(sheet, LockpickingSheet.IRON_FRAME));
    assertEquals(4, notches(sheet, LockpickingSheet.DIAMOND_FRAME));
    assertEquals(5, notches(sheet, LockpickingSheet.NETHERITE_FRAME));
  }

  @Test
  void theFeedbackBadgesDifferInShapeAndNotOnlyInColour() throws IOException {
    final BufferedImage sheet = read();
    final Set<Integer> binding = glyph(sheet, LockpickingSheet.BINDING);
    final Set<Integer> set = glyph(sheet, LockpickingSheet.SET);
    final Set<Integer> failed = glyph(sheet, LockpickingSheet.FAILED);

    assertNotEquals(binding, set);
    assertNotEquals(set, failed);
    assertNotEquals(binding, failed);
  }

  private int notches(final BufferedImage sheet, final SheetRegion frame) {
    final int row = frame.y() + frame.height() / 2;
    final int well = sheet.getRGB(frame.x() + 6, row);
    int runs = 0;
    boolean inside = false;
    for (int x = frame.x() + 6; x < frame.right() - 6; x++) {
      final boolean lit = sheet.getRGB(x, row) != well;
      if (lit && !inside) {
        runs++;
      }
      inside = lit;
    }
    return runs;
  }

  private Set<Integer> glyph(final BufferedImage sheet, final SheetRegion badge) {
    final int ground = sheet.getRGB(badge.x() + 3, badge.y() + 3);
    final Set<Integer> lit = new HashSet<>();
    for (int y = 0; y < badge.height(); y++) {
      for (int x = 0; x < badge.width(); x++) {
        if (sheet.getRGB(badge.x() + x, badge.y() + y) != ground) {
          lit.add(y * badge.width() + x);
        }
      }
    }
    return lit;
  }

  private BufferedImage read() throws IOException {
    try (InputStream source =
        LockpickingSheetTest.class.getResourceAsStream(LockpickingSheet.RESOURCE_PATH)) {
      assertNotNull(source, "the lockpicking sheet is missing");
      return ImageIO.read(source);
    }
  }
}
