package com.grahambartley.heistcraft.tools.doormodel.compose;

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
}
