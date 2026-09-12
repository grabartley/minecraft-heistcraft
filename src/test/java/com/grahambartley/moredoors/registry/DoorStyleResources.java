package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.art.PaletteSprite;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;

public record DoorStyleResources(String style) {

  public static final Path RESOURCE_ROOT = Path.of("src/main/resources");
  public static final Path ART_ROOT = Path.of("art");

  private static final Path ASSETS = RESOURCE_ROOT.resolve("assets").resolve(MoreDoors.MOD_ID);
  private static final Path DATA = RESOURCE_ROOT.resolve("data").resolve(MoreDoors.MOD_ID);
  private static final List<String> HALVES = List.of("bottom", "top");
  private static final List<String> HINGES = List.of("left", "right");
  private static final List<String> SWINGS = List.of("", "_open");

  public List<Path> requiredFiles() {
    final List<Path> files = new ArrayList<>();
    files.add(ASSETS.resolve("blockstates").resolve(style + ".json"));
    for (final String half : HALVES) {
      for (final String hinge : HINGES) {
        for (final String swing : SWINGS) {
          files.add(
              ASSETS
                  .resolve("models/block")
                  .resolve(style + "_" + half + "_" + hinge + swing + ".json"));
        }
      }
    }
    files.add(ASSETS.resolve("models/item").resolve(style + ".json"));
    files.add(DATA.resolve("recipe").resolve(style + ".json"));
    files.add(DATA.resolve("loot_table/blocks").resolve(style + ".json"));
    files.addAll(spritePairs().values());
    return files;
  }

  public Map<Path, Path> spritePairs() {
    final Map<Path, Path> pairs = new LinkedHashMap<>();
    for (final String half : HALVES) {
      pairs.put(
          ART_ROOT.resolve("block").resolve(style + "_" + half + ".sprite.txt"),
          ASSETS.resolve("textures/block").resolve(style + "_" + half + ".png"));
    }
    pairs.put(
        ART_ROOT.resolve("item").resolve(style + ".sprite.txt"),
        ASSETS.resolve("textures/item").resolve(style + ".png"));
    return pairs;
  }

  public String translationKey() {
    return "block." + MoreDoors.MOD_ID + "." + style;
  }

  public List<Path> missingFiles() {
    return requiredFiles().stream().filter(path -> !Files.isRegularFile(path)).toList();
  }

  public static Optional<String> firstPixelMismatch(final Path source, final Path shipped)
      throws IOException {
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
              + ", source declares "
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
