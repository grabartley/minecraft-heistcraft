package com.grahambartley.heistcraft.tools.doormodel.edges;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public final class DoorEdges {

  static final Pattern CELL =
      Pattern.compile(
          "_(bottom|middle|top|flap)(?:_(?:none|above|below))?"
              + "_(first|inner|last|only)_(left|right)(?:_(?:back|forward))?\\.json$");

  private DoorEdges() {}

  public static int run(final Path assets) {
    int changed = 0;
    for (final Path file : models(assets)) {
      final Matcher match = CELL.matcher(file.toString());
      if (!match.find()) {
        continue;
      }
      final Map<String, Object> doc = JsonReader.object(file);
      @SuppressWarnings("unchecked")
      final List<Map<String, Object>> elements =
          (List<Map<String, Object>>) doc.getOrDefault("elements", List.of());
      boolean any = false;
      for (final EdgeStagger.Edge edge :
          EdgeStagger.outerEdges(match.group(1), match.group(2), match.group(3))) {
        any |= EdgeStagger.stagger(elements, edge);
      }
      if (any) {
        BlockModels.write(file, doc);
        changed++;
      }
    }
    return changed;
  }

  private static List<Path> models(final Path assets) {
    final Path folder = assets.resolve("models/block");
    if (!Files.isDirectory(folder)) {
      return List.of();
    }
    try (Stream<Path> files = Files.list(folder)) {
      return files
          .filter(f -> f.getFileName().toString().endsWith(".json"))
          .sorted((a, b) -> a.toString().compareTo(b.toString()))
          .toList();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
