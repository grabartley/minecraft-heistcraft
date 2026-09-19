package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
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
  void everyRegionHoldsArtRatherThanEmptyCanvas() throws IOException {
    final BufferedImage sheet = read();
    for (final SheetRegion region : LockpickingSheet.REGIONS) {
      int opaque = 0;
      for (int y = region.y(); y < region.bottom(); y++) {
        for (int x = region.x(); x < region.right(); x++) {
          if ((sheet.getRGB(x, y) >>> 24) > 0) {
            opaque++;
          }
        }
      }
      assertTrue(opaque > 0, "region " + region + " is empty");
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
