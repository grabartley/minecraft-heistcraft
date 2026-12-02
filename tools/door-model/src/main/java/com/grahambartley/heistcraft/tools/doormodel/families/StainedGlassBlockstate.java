package com.grahambartley.heistcraft.tools.doormodel.families;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.slice.BlockModels;
import com.grahambartley.heistcraft.tools.doormodel.slice.CellSlicer;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class StainedGlassBlockstate {

  private StainedGlassBlockstate() {}

  public static void rewrite(final Path file) {
    BlockModels.writeIndented(file, Map.of("variants", withColumns(JsonReader.object(file))));
  }

  @SuppressWarnings("unchecked")
  static Map<String, Object> withColumns(final Map<String, Object> doc) {
    final Map<String, Object> variants = new LinkedHashMap<>();
    for (final Map.Entry<String, Object> entry :
        ((Map<String, Object>) doc.get("variants")).entrySet()) {
      final String key = entry.getKey();
      final Map<String, Object> variant = (Map<String, Object>) entry.getValue();
      if (key.contains("column=")) {
        variants.put(key, variant);
        continue;
      }
      for (final String col : CellSlicer.COLUMNS.keySet()) {
        final Map<String, String> parts = new TreeMap<>();
        for (final String part : key.split(",")) {
          final String[] pair = part.split("=");
          parts.put(pair[0], pair[1]);
        }
        parts.put("column", col);
        final String segment = parts.get("segment");
        final Map<String, Object> out = new LinkedHashMap<>(variant);
        out.put(
            "model",
            ((String) variant.get("model"))
                .replace("_" + segment + "_", "_" + segment + "_" + col + "_"));
        variants.put(
            parts.entrySet().stream()
                .map(p -> p.getKey() + "=" + p.getValue())
                .collect(Collectors.joining(",")),
            out);
      }
    }
    return variants;
  }
}
