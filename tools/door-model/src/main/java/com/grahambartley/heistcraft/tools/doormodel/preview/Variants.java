package com.grahambartley.heistcraft.tools.doormodel.preview;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public final class Variants {

  private Variants() {}

  public static Object lookup(final Map<String, Object> variants, final Map<String, String> want) {
    for (final Map.Entry<String, Object> variant : variants.entrySet()) {
      final Map<String, String> parts = properties(variant.getKey());
      if (want.entrySet().stream()
          .allMatch(w -> parts.getOrDefault(w.getKey(), w.getValue()).equals(w.getValue()))) {
        return variant.getValue();
      }
    }
    throw new IllegalArgumentException(
        want.entrySet().stream()
            .map(w -> "'" + w.getKey() + "': '" + w.getValue() + "'")
            .collect(Collectors.joining(", ", "no variant for {", "}")));
  }

  private static Map<String, String> properties(final String key) {
    final Map<String, String> parts = new HashMap<>();
    for (final String part : key.split(",", -1)) {
      final String[] pair = part.split("=", -1);
      if (pair.length != 2) {
        throw new IllegalArgumentException("Not a blockstate key: " + key);
      }
      parts.put(pair[0], pair[1]);
    }
    return parts;
  }
}
