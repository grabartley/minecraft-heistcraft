package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

  private BufferedImage read() throws IOException {
    try (InputStream source =
        LockpickingSheetTest.class.getResourceAsStream(LockpickingSheet.RESOURCE_PATH)) {
      assertNotNull(source, "the lockpicking sheet is missing");
      return ImageIO.read(source);
    }
  }
}
