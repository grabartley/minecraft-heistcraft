package com.grahambartley.moredoors.art;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import javax.imageio.ImageIO;

public record ShippedSprite(Path source, Path shipped) {

  public Optional<String> firstMismatch() throws IOException {
    if (!Files.isRegularFile(source)) {
      return Optional.of(source + " has no text source");
    }
    if (!Files.isRegularFile(shipped)) {
      return Optional.of(shipped + " was never generated from " + source);
    }
    final PaletteSprite sprite = PaletteSprite.parse(source);
    final BufferedImage image = ImageIO.read(shipped.toFile());
    if (image == null) {
      return Optional.of(shipped + " could not be decoded as an image");
    }
    if (image.getWidth() != sprite.canvas() || image.getHeight() != sprite.canvas()) {
      return Optional.of(
          shipped
              + " is "
              + image.getWidth()
              + "x"
              + image.getHeight()
              + ", "
              + source
              + " declares "
              + sprite.canvas());
    }
    for (int y = 0; y < sprite.canvas(); y++) {
      for (int x = 0; x < sprite.canvas(); x++) {
        if (sprite.pixelAt(x, y) != image.getRGB(x, y)) {
          return Optional.of(shipped + " differs from " + source + " at " + x + "," + y);
        }
      }
    }
    return Optional.empty();
  }
}
