package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.LockMetal;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class LockpickingSheetTest {

  private static final String RESOURCE_PATH =
      "/assets/"
          + LockpickingSheet.TEXTURE.getNamespace()
          + "/"
          + LockpickingSheet.TEXTURE.getPath();

  @Test
  @DisplayName("the sheet ships at the size its regions are cut from")
  void shipsAtTheDeclaredSize() throws IOException {
    final BufferedImage sheet = read();

    assertEquals(LockpickingSheet.SHEET_SIZE, sheet.getWidth());
    assertEquals(LockpickingSheet.SHEET_SIZE, sheet.getHeight());
  }

  @ParameterizedTest
  @EnumSource(LockpickingSheet.class)
  @DisplayName("every region falls inside the sheet")
  void everyRegionFallsInsideTheSheet(final LockpickingSheet entry) {
    assertTrue(
        entry.region().right() <= LockpickingSheet.SHEET_SIZE
            && entry.region().bottom() <= LockpickingSheet.SHEET_SIZE,
        entry + " runs off the sheet");
  }

  @Test
  @DisplayName("no two regions share a pixel")
  void noTwoRegionsShareAPixel() {
    for (final LockpickingSheet first : LockpickingSheet.values()) {
      for (final LockpickingSheet second : LockpickingSheet.values()) {
        if (first.ordinal() < second.ordinal()) {
          assertFalse(first.region().overlaps(second.region()), first + " overlaps " + second);
        }
      }
    }
  }

  @ParameterizedTest
  @EnumSource(LockpickingSheet.class)
  @DisplayName("every region is shaded rather than flat filled")
  void everyRegionIsShadedRatherThanAFlatFill(final LockpickingSheet entry) throws IOException {
    final BufferedImage sheet = read();
    final Set<Integer> tones = new HashSet<>();
    for (int y = entry.region().y(); y < entry.region().bottom(); y++) {
      for (int x = entry.region().x(); x < entry.region().right(); x++) {
        final int pixel = sheet.getRGB(x, y);
        if ((pixel >>> 24) > 0) {
          tones.add(pixel);
        }
      }
    }

    assertTrue(tones.size() >= 3, entry + " carries only " + tones.size() + " tones");
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a tier frame carries as many notches as the metal is hard to pick")
  void tierFramesRankTheMetalsTheWayPickingDoes(final LockMetal metal) throws IOException {
    final int expected = LockMetal.softestFirst().indexOf(metal) + 1;

    assertEquals(expected, notches(read(), LockpickingSheet.frameFor(metal).region()));
  }

  @Test
  @DisplayName("the feedback badges differ in shape and not only in colour")
  void theFeedbackBadgesDifferInShape() throws IOException {
    final BufferedImage sheet = read();

    assertNotEquals(glyph(sheet, LockpickingSheet.BINDING), glyph(sheet, LockpickingSheet.SET));
    assertNotEquals(glyph(sheet, LockpickingSheet.SET), glyph(sheet, LockpickingSheet.FAILED));
    assertNotEquals(glyph(sheet, LockpickingSheet.BINDING), glyph(sheet, LockpickingSheet.FAILED));
  }

  @Test
  @DisplayName("a broken pick and a tensioned wrench differ in shape from their healthy states")
  void theToolStatesDifferInShape() throws IOException {
    final BufferedImage sheet = read();

    assertNotEquals(
        glyph(sheet, LockpickingSheet.PICK), glyph(sheet, LockpickingSheet.PICK_BROKEN));
    assertNotEquals(
        glyph(sheet, LockpickingSheet.WRENCH_SLACK), glyph(sheet, LockpickingSheet.WRENCH_APPLIED));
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

  private Set<Integer> glyph(final BufferedImage sheet, final LockpickingSheet entry) {
    final SheetRegion region = entry.region();
    final int ground = sheet.getRGB(region.x() + 3, region.y() + 3);
    final Set<Integer> lit = new HashSet<>();
    for (int y = 0; y < region.height(); y++) {
      for (int x = 0; x < region.width(); x++) {
        if (sheet.getRGB(region.x() + x, region.y() + y) != ground) {
          lit.add(y * region.width() + x);
        }
      }
    }
    return lit;
  }

  private BufferedImage read() throws IOException {
    try (InputStream source = LockpickingSheetTest.class.getResourceAsStream(RESOURCE_PATH)) {
      assertNotNull(source, "the lockpicking sheet is missing");
      return ImageIO.read(source);
    }
  }
}
