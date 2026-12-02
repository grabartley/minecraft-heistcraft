package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.LockMetal;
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

class LockFaceSheetTest {

  private static final String RESOURCE_PATH =
      "/assets/" + LockFaceSheet.TEXTURE.getNamespace() + "/" + LockFaceSheet.TEXTURE.getPath();

  @Test
  @DisplayName("the sheet ships at the size its regions are cut from")
  void shipsAtTheDeclaredSize() throws IOException {
    final BufferedImage sheet = read();

    assertEquals(LockFaceSheet.SHEET_SIZE, sheet.getWidth());
    assertEquals(LockFaceSheet.SHEET_SIZE, sheet.getHeight());
  }

  @Test
  @DisplayName("the face and the plug do not share a pixel")
  void theRegionsDoNotOverlap() {
    assertFalse(LockFaceSheet.FACE.region().overlaps(LockFaceSheet.PLUG.region()));
  }

  @ParameterizedTest
  @EnumSource(LockFaceSheet.class)
  @DisplayName("every region is a round, shaded disc: filled at the centre, clear at the corner")
  void everyRegionIsARoundDisc(final LockFaceSheet entry) throws IOException {
    final BufferedImage sheet = read();
    final SheetRegion region = entry.region();
    final Set<Integer> tones = new HashSet<>();
    for (int y = region.y(); y < region.bottom(); y++) {
      for (int x = region.x(); x < region.right(); x++) {
        tones.add(sheet.getRGB(x, y));
      }
    }

    assertEquals(0, sheet.getRGB(region.x(), region.y()) >>> 24);
    assertEquals(0xFF, sheet.getRGB(region.x() + region.width() / 2, region.y() + 8) >>> 24);
    assertTrue(tones.size() >= 3, entry + " carries only " + tones.size() + " tones");
  }

  @Test
  @DisplayName("every metal has its own tint")
  void everyMetalHasItsOwnTint() {
    final Set<Integer> tints = new HashSet<>();
    for (final LockMetal metal : LockMetal.values()) {
      tints.add(LockFaceSheet.tintOf(metal));
    }

    assertEquals(LockMetal.values().length, tints.size());
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a tint is an opaque colour value")
  void tintsFitInARgbValue(final LockMetal metal) {
    assertEquals(0, LockFaceSheet.tintOf(metal) >>> 24);
  }

  private BufferedImage read() throws IOException {
    try (InputStream source = LockFaceSheetTest.class.getResourceAsStream(RESOURCE_PATH)) {
      assertNotNull(source, "the lock face sheet is missing");
      return ImageIO.read(source);
    }
  }
}
