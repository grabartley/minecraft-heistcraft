package com.grahambartley.moredoors.art;

import com.grahambartley.moredoors.MoreDoors;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public record ItemArt(String name) {

  public static final Path SOURCE_ROOT = Path.of("art/item");
  public static final Path SHIPPED_ROOT =
      Path.of("src/main/resources/assets").resolve(MoreDoors.MOD_ID).resolve("textures/item");

  private static final String SOURCE_SUFFIX = ".sprite.txt";
  private static final String SHIPPED_SUFFIX = ".png";

  public Path source() {
    return SOURCE_ROOT.resolve(name + SOURCE_SUFFIX);
  }

  public Path shipped() {
    return SHIPPED_ROOT.resolve(name + SHIPPED_SUFFIX);
  }

  public ShippedSprite sprite() {
    return new ShippedSprite(source(), shipped());
  }

  public static List<String> authored() throws IOException {
    return namesIn(SOURCE_ROOT, SOURCE_SUFFIX);
  }

  public static List<String> shippedNames() throws IOException {
    return namesIn(SHIPPED_ROOT, SHIPPED_SUFFIX);
  }

  private static List<String> namesIn(final Path directory, final String suffix)
      throws IOException {
    if (!Files.isDirectory(directory)) {
      return List.of();
    }
    try (Stream<Path> files = Files.list(directory)) {
      return files
          .map(path -> path.getFileName().toString())
          .filter(fileName -> fileName.endsWith(suffix))
          .map(fileName -> fileName.substring(0, fileName.length() - suffix.length()))
          .sorted()
          .toList();
    }
  }
}
