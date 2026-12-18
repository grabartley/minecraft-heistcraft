package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.slice.CubeElement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ClusterPart implements LeafPart {

  @Override
  public boolean stretches() {
    return false;
  }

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
    final List<double[]> crystals = crystals(Rule.resolve(spec.get("crystals"), size));
    final double reach =
        Math.max(
            tall / 2,
            width * (crystals.stream().mapToDouble(c -> Math.abs(c[2])).max().orElseThrow() + 0.5));
    final double base = layout.openingUp().at(at.get(1), tall / 2) - tall / 2;
    final double middle = layout.openingAlong().at(at.get(0), reach);
    final String material = Spec.text(spec, "material");
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final double[] crystal : crystals) {
      final double length = Math.max(1, Math.rint(tall * crystal[1] * 2) / 2);
      final Map<String, Object> cube =
          Cubes.through(
              material,
              proud,
              new Span(base, base + length),
              Span.around(middle + crystal[2] * width, width));
      cubes.add(crystal[0] == 0 ? cube : Cubes.turned(cube, crystal[0], base, middle));
    }
    return cubes;
  }

  static List<double[]> crystals(final Object raw) {
    final List<double[]> crystals = Spec.tuples(raw, 3, "a crystal of [angle, share, offset]");
    if (crystals.isEmpty()) {
      throw new IllegalArgumentException("A cluster needs at least one crystal");
    }
    for (final double[] crystal : crystals) {
      if (crystal[0] != 0 && !CubeElement.ANGLES.contains(crystal[0])) {
        throw new IllegalArgumentException(
            "A crystal leans 0, 22.5 or 45 degrees either way, not " + crystal[0]);
      }
      if (crystal[1] <= 0 || crystal[1] > 1) {
        throw new IllegalArgumentException(
            "A crystal is a share of the size above 0 and at most 1, not " + crystal[1]);
      }
      if (Math.abs(crystal[2]) > 1) {
        throw new IllegalArgumentException(
            "A crystal stands at most one width off the middle, not " + crystal[2]);
      }
    }
    return crystals;
  }
}
