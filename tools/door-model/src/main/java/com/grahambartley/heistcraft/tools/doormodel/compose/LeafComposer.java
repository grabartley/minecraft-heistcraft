package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class LeafComposer {

  private LeafComposer() {}

  @SuppressWarnings("unchecked")
  public static List<Map<String, Object>> compose(
      final Map<String, Object> recipe, final LeafSize size) {
    final LeafLayout layout = LeafLayout.of(Spec.child(recipe, "layout"), size);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Object raw : (List<Object>) recipe.getOrDefault("parts", List.of())) {
      final Map<String, Object> spec = (Map<String, Object>) raw;
      if (Rule.number(spec.get("when"), size, 1) > 0) {
        cubes.addAll(LeafParts.of(Spec.text(spec, "part")).cubes(spec, layout));
      }
    }
    return Carving.carve(cubes);
  }
}
