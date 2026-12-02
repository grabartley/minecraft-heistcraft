package com.grahambartley.heistcraft.tools.doormodel.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HardwareSheetTest {

  private static final Path SHIPPED =
      Path.of("../../src/main/resources/assets/heistcraft/textures/block/door_hardware.png");
  private static final HardwareSheet.Ramp RAMP =
      new HardwareSheet.Ramp("light", "base", "mid", "dark");

  @TempDir Path root;

  private static BufferedImage read(final Path file) throws IOException {
    return ImageIO.read(file.toFile());
  }

  private static void assertSamePixels(final BufferedImage expected, final BufferedImage actual) {
    assertEquals(expected.getWidth(), actual.getWidth());
    assertEquals(expected.getHeight(), actual.getHeight());
    for (int y = 0; y < expected.getHeight(); y++) {
      for (int x = 0; x < expected.getWidth(); x++) {
        assertEquals(
            Integer.toHexString(expected.getRGB(x, y)),
            Integer.toHexString(actual.getRGB(x, y)),
            "pixel " + x + "," + y);
      }
    }
  }

  @Test
  void drawsTheShippedSheetPixelForPixel() throws IOException {
    assertSamePixels(read(SHIPPED), HardwareSheet.draw());
  }

  @Test
  void writesTheShippedSheetIntoNewFolders() throws IOException {
    final Path file = root.resolve("nested/folder/door_hardware.png");
    HardwareSheet.write(file);
    assertSamePixels(read(SHIPPED), read(file));
  }

  @Test
  void writeFailsWhenTheFolderCannotBeMade() throws IOException {
    final Path blocker = Files.writeString(root.resolve("blocker"), "");
    assertThrows(
        UncheckedIOException.class, () -> HardwareSheet.write(blocker.resolve("sheet.png")));
  }

  @Test
  void leavesTheRowsBelowTheRampsClear() {
    final BufferedImage sheet = HardwareSheet.draw();
    for (int y = HardwareSheet.RAMPS.size() * HardwareSheet.SWATCH; y < HardwareSheet.SIZE; y++) {
      for (int x = 0; x < HardwareSheet.SIZE; x++) {
        assertEquals(0, sheet.getRGB(x, y));
      }
    }
  }

  @ParameterizedTest
  @CsvSource({
    "bevel, 0, 3, light",
    "bevel, 3, 0, light",
    "bevel, 0, 7, light",
    "bevel, 7, 3, dark",
    "bevel, 3, 7, dark",
    "bevel, 6, 3, mid",
    "bevel, 6, 7, dark",
    "bevel, 3, 3, base",
    "flat, 0, 0, base",
    "flat, 7, 7, base",
    "stud, 0, 0, dark",
    "stud, 1, 3, dark",
    "stud, 6, 6, dark",
    "stud, 2, 2, light",
    "stud, 3, 3, light",
    "stud, 4, 4, base",
    "stud, 2, 4, base",
    "stud, 5, 2, mid",
    "stud, 3, 5, mid",
    "stud, 5, 5, mid",
    "stud, 5, 6, dark"
  })
  void picksTheRampShadeForEachPixel(
      final String kind, final int x, final int y, final String shade) {
    assertEquals(shade, HardwareSheet.colour(kind, RAMP, x, y, new PythonRandom(7)));
  }

  @Test
  void roughPixelsFollowCpythonsDraws() {
    final PythonRandom rng = new PythonRandom(7);
    final List<String> shades = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
      shades.add(HardwareSheet.colour("rough", RAMP, 0, 0, rng));
    }
    assertEquals(
        List.of("base", "base", "light", "light", "light", "base", "base", "light"), shades);
  }

  @ParameterizedTest
  @CsvSource({"#E4E7EA, ffe4e7ea", "#000000, ff000000", "#1F1B1C, ff1f1b1c"})
  void readsHexAsOpaqueArgb(final String hex, final String argb) {
    assertEquals(argb, Integer.toHexString(HardwareSheet.argb(hex)));
  }
}
