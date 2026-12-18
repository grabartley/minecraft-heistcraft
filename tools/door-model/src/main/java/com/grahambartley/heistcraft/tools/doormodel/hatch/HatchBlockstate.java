package com.grahambartley.heistcraft.tools.doormodel.hatch;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HatchBlockstate {

  static final List<String> FACINGS = List.of("east", "south", "west", "north");

  private HatchBlockstate() {}

  public static Map<String, Object> composed(final String style) {
    final Map<String, Object> variants = new LinkedHashMap<>();
    for (int i = 0; i < FACINGS.size(); i++) {
      final String facing = FACINGS.get(i);
      variants.put("facing=" + facing + ",open=false", model("heistcraft:block/" + style, 0));
      variants.put(
          "facing=" + facing + ",open=true",
          model("heistcraft:block/" + style + "_hinge", i * 90L));
    }
    return Map.of("variants", variants);
  }

  public static Map<String, Object> variants(final String style) {
    final Map<String, Object> variants = new LinkedHashMap<>();
    for (int i = 0; i < FACINGS.size(); i++) {
      final String facing = FACINGS.get(i);
      final long y = i * 90L;
      for (final String col : HatchCells.CELLS.keySet()) {
        for (final String row : HatchCells.CELLS.keySet()) {
          variants.put(
              "column=" + col + ",facing=" + facing + ",open=false,row=" + row,
              model("heistcraft:block/" + style + "_" + col + "_" + row, y));
          variants.put(
              "column=" + col + ",facing=" + facing + ",open=true,row=" + row,
              model("heistcraft:block/" + style + "_hinge", y));
        }
      }
    }
    final Map<String, Object> doc = new LinkedHashMap<>();
    doc.put("variants", variants);
    return doc;
  }

  private static Map<String, Object> model(final String model, final long y) {
    final Map<String, Object> variant = new LinkedHashMap<>();
    variant.put("model", model);
    if (y != 0) {
      variant.put("y", y);
    }
    return variant;
  }
}
