package com.grahambartley.moredoors.tools.structures.files;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class ShippedDiff {

  private ShippedDiff() {}

  public static List<String> differences(
      final Path generated,
      final Set<String> written,
      final Path shipped,
      final List<String> ownedFolders) {
    final List<String> found = new ArrayList<>();
    for (final String relative : written) {
      final Path theirs = shipped.resolve(relative);
      if (!Files.exists(theirs)) {
        found.add("not shipped: " + relative);
      } else if (!same(generated.resolve(relative), theirs)) {
        found.add("differs: " + relative);
      }
    }
    for (final String folder : ownedFolders) {
      for (final String relative : files(shipped, folder)) {
        if (!written.contains(relative)) {
          found.add("not generated: " + relative);
        }
      }
    }
    return found;
  }

  static boolean same(final Path ours, final Path theirs) {
    if (ours.toString().endsWith(".nbt")) {
      return Arrays.equals(OutputTree.uncompressed(ours), OutputTree.uncompressed(theirs));
    }
    try {
      return Arrays.equals(Files.readAllBytes(ours), Files.readAllBytes(theirs));
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static List<String> files(final Path shipped, final String folder) {
    final Path root = shipped.resolve(folder);
    if (!Files.isDirectory(root)) {
      return List.of();
    }
    try (Stream<Path> walk = Files.walk(root)) {
      return walk.filter(Files::isRegularFile)
          .map(file -> shipped.relativize(file).toString().replace('\\', '/'))
          .sorted()
          .toList();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
