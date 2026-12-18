package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ClusterPart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final double tall = Spec.number(spec, "size", size, 6);
    final double width = Math.max(1, Math.rint(tall / 3 * 2) / 2);
    final double proud = Spec.number(spec, "proud", size, 0.3);
    final List<Double> at = Rule.numbers(spec.get("at"), size);
    if (at.size() != 2) {
      throw new IllegalArgumentException("A cluster sits at [along, up] shares of the opening");
    }
    final double base = SpotsPart.inside(layout.openingUp(), at.get(1), tall / 2) - tall / 2;
    final double middle = SpotsPart.inside(layout.openingAlong(), at.get(0), tall / 2);
    final String material = Spec.text(spec, "material");
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final double[] crystal : crystals(spec.get("crystals"))) {
      final double length = Math.max(1, Math.rint(tall * crystal[1] * 2) / 2);
      final Map<String, Object> cube =
          Cubes.through(
              material,
              proud,
              new Span(base, base + length),
              Span.around(middle + crystal[2] * width, width));
      cubes.add(crystal[0] == 0 ? cube : Cubes.turned(cube, crystal[0]));
    }
    return cubes;
  }

  static List<double[]> crystals(final Object raw) {
    final List<double[]> crystals = Spec.tuples(raw, 3, "a crystal of [angle, share, offset]");
    if (crystals.isEmpty()) {
      throw new IllegalArgumentException("A cluster needs at least one crystal");
    }
    return crystals;
  }
}
