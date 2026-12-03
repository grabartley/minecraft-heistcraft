package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Rule {

  private Rule() {}

  public static Object resolve(final Object spec, final LeafSize size) {
    if (!(spec instanceof Map<?, ?> table) || !table.containsKey("by")) {
      return spec;
    }
    if (!(table.get("values") instanceof List<?> values)) {
      throw new IllegalArgumentException("A rule needs a list of values: " + spec);
    }
    if (!(table.get("by") instanceof String by)) {
      throw new IllegalArgumentException("A rule goes by a name: " + spec);
    }
    final int cells = cells(by, size);
    if (values.size() < cells) {
      throw new IllegalArgumentException(
          "A rule by " + table.get("by") + " has no value for " + cells + ": " + spec);
    }
    return values.get(cells - 1);
  }

  public static double number(final Object spec, final LeafSize size, final double fallback) {
    final Object value = resolve(spec, size);
    if (value == null) {
      return fallback;
    }
    if (value instanceof Number number) {
      return number.doubleValue();
    }
    throw new IllegalArgumentException("Not a number: " + value);
  }

  public static List<Double> numbers(final Object spec, final LeafSize size) {
    final Object value = resolve(spec, size);
    final List<Double> out = new ArrayList<>();
    if (value == null) {
      return out;
    }
    if (value instanceof Number number) {
      out.add(number.doubleValue());
      return out;
    }
    if (!(value instanceof List<?> list)) {
      throw new IllegalArgumentException("Not a list of numbers: " + value);
    }
    for (final Object item : list) {
      if (!(item instanceof Number number)) {
        throw new IllegalArgumentException("Not a number: " + item);
      }
      out.add(number.doubleValue());
    }
    return out;
  }

  private static int cells(final String by, final LeafSize size) {
    return switch (by) {
      case "width" -> size.width();
      case "height" -> size.height();
      case "min" -> Math.min(size.width(), size.height());
      case "max" -> Math.max(size.width(), size.height());
      case "scale" -> Math.min(size.height(), size.width() + 1);
      default -> throw new IllegalArgumentException("A rule cannot go by " + by);
    };
  }
}
