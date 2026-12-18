package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Spec {

  private Spec() {}

  public static String text(final Map<String, Object> spec, final String key) {
    if (!(spec.get(key) instanceof String text)) {
      throw new IllegalArgumentException("A " + spec.get("part") + " part needs " + key);
    }
    return text;
  }

  public static String text(
      final Map<String, Object> spec, final String key, final String fallback) {
    return spec.get(key) instanceof String text ? text : fallback;
  }

  public static double number(
      final Map<String, Object> spec,
      final String key,
      final LeafSize size,
      final double fallback) {
    return Rule.number(spec.get(key), size, fallback);
  }

  @SuppressWarnings("unchecked")
  public static Map<String, Object> child(final Map<String, Object> spec, final String key) {
    return spec.get(key) instanceof Map<?, ?> child ? (Map<String, Object>) child : Map.of();
  }

  public static List<double[]> tuples(final Object raw, final int size, final String shape) {
    if (!(raw instanceof List<?> list)) {
      throw new IllegalArgumentException("Expected a list of " + shape + ": " + raw);
    }
    final List<double[]> tuples = new ArrayList<>();
    for (final Object item : list) {
      if (!(item instanceof List<?> tuple)
          || tuple.size() != size
          || !tuple.stream().allMatch(Number.class::isInstance)) {
        throw new IllegalArgumentException("Each item is " + shape + ": " + item);
      }
      tuples.add(tuple.stream().mapToDouble(n -> ((Number) n).doubleValue()).toArray());
    }
    return tuples;
  }
}
