package com.grahambartley.moredoors.art;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ShippedSpriteTest {

  @TempDir Path workspace;

  @Test
  @DisplayName("a png generated from its source reports no mismatch")
  void aMatchingPairReportsNothing() throws IOException {
    final Optional<String> mismatch = pair(0xFFFF0000, 0xFFFF0000, 1).firstMismatch();

    assertTrue(mismatch.isEmpty(), mismatch.orElse(""));
  }

  @Test
  @DisplayName("a png whose pixels drifted from the source names the first wrong coordinate")
  void aDriftedPixelIsNamedWithItsCoordinate() throws IOException {
    final Optional<String> mismatch = pair(0xFFFF0000, 0xFF00FF00, 1).firstMismatch();

    assertTrue(mismatch.orElse("").endsWith(" at 0,0"), mismatch.orElse("nothing reported"));
  }

  @Test
  @DisplayName("a png at the wrong size is refused rather than compared pixel by pixel")
  void aSizeDisagreementIsReported() throws IOException {
    final Optional<String> mismatch = pair(0xFFFF0000, 0xFFFF0000, 2).firstMismatch();

    assertTrue(mismatch.orElse("").contains("2x2"), mismatch.orElse("nothing reported"));
  }

  @Test
  @DisplayName("a source with no generated png is named rather than throwing")
  void anUngeneratedPngIsNamed() throws IOException {
    final Path source = writeSource(0xFFFF0000);
    final Path missing = workspace.resolve("never-generated.png");

    final Optional<String> mismatch = new ShippedSprite(source, missing).firstMismatch();

    assertTrue(mismatch.orElse("").contains("never generated"), mismatch.orElse(""));
  }

  @Test
  @DisplayName("a png with no text source is named rather than throwing")
  void anUnsourcedPngIsNamed() throws IOException {
    final Path missing = workspace.resolve("absent.sprite.txt");
    final Path shipped = writeImage(0xFFFF0000, 1);

    final Optional<String> mismatch = new ShippedSprite(missing, shipped).firstMismatch();

    assertTrue(mismatch.orElse("").contains("no text source"), mismatch.orElse(""));
  }

  private ShippedSprite pair(final int sourceColour, final int shippedColour, final int shippedSize)
      throws IOException {
    return new ShippedSprite(writeSource(sourceColour), writeImage(shippedColour, shippedSize));
  }

  private Path writeSource(final int colour) throws IOException {
    final Path source = workspace.resolve("sample.sprite.txt");
    Files.write(
        source,
        List.of("# a = " + String.format("%06X", colour & 0xFFFFFF), "# canvas = 1", "a"),
        StandardCharsets.UTF_8);
    return source;
  }

  private Path writeImage(final int colour, final int size) throws IOException {
    final Path shipped = workspace.resolve("sample" + size + colour + ".png");
    final BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < size; y++) {
      for (int x = 0; x < size; x++) {
        image.setRGB(x, y, colour);
      }
    }
    ImageIO.write(image, "png", shipped.toFile());
    return shipped;
  }
}
