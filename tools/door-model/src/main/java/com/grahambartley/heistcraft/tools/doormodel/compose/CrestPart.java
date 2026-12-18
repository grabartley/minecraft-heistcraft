package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CrestPart implements LeafPart {

  private static final double DIAGONAL = 45;

  @Override
  public boolean stretches() {
    return false;
  }

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final double side = Spec.number(spec, "size", size, 0);
    if (side <= 0) {
      return List.of();
    }
    final double proud = Spec.number(spec, "proud", size, 0.45);
    final Bay bay = bay(spec, layout);
    final double y = Spec.number(spec, "y", size, bay.up().centre());
    final double z = Spec.number(spec, "along", size, bay.along().centre());
    final Span up = Span.around(y < 0 ? size.high() + y : y, side);
    final Span along = Span.around(z < 0 ? size.wide() + z : z, side);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    cubes.add(Cubes.turned(Cubes.through(Spec.text(spec, "material"), proud, up, along), DIAGONAL));
    if (spec.get("boss") instanceof String boss) {
      final double inner = Math.max(1, Math.rint(side / 3));
      cubes.add(
          Cubes.through(
              boss,
              proud + 0.15,
              Span.around(up.centre(), inner),
              Span.around(along.centre(), inner)));
    }
    return cubes;
  }

  static Bay bay(final Map<String, Object> spec, final LeafLayout layout) {
    final List<Bay> bays = layout.bays();
    final Bay first = bays.get(0);
    final int row =
        Math.max(
            0,
            Math.min(
                first.rows() - 1, (int) Spec.number(spec, "row", layout.size(), first.rows() / 2)));
    return bays.get(row * first.columns() + first.columns() / 2);
  }
}
