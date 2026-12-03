package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BaysPart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final double margin = Spec.number(spec, "margin", size, 2);
    final double smallest = Spec.number(spec, "smallest", size, 3);
    final String which = Spec.text(spec, "rows", "all");
    final Map<String, Object> bead = Spec.child(spec, "bead");
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Bay bay : layout.bays()) {
      if (!bay.matches(which)
          || bay.along().length() - 2 * margin < smallest
          || bay.up().length() - 2 * margin < smallest) {
        continue;
      }
      final Span along = bay.along().shrunk(margin);
      final Span up = bay.up().shrunk(margin);
      if (spec.get("material") instanceof String material) {
        cubes.add(Cubes.through(material, Spec.number(spec, "proud", size, 0.3), up, along));
      }
      if (!bead.isEmpty()) {
        cubes.addAll(ring(bead, size, up, along));
      }
    }
    return cubes;
  }

  static List<Map<String, Object>> ring(
      final Map<String, Object> bead, final LeafSize size, final Span up, final Span along) {
    final String material = Spec.text(bead, "material");
    final double width = Spec.number(bead, "width", size, 0.5);
    final double proud = Spec.number(bead, "proud", size, 0.45);
    final Span sides = up.shrunk(width);
    return List.of(
        Cubes.through(material, proud, new Span(up.from(), up.from() + width), along),
        Cubes.through(material, proud, new Span(up.to() - width, up.to()), along),
        Cubes.through(material, proud, sides, new Span(along.from(), along.from() + width)),
        Cubes.through(material, proud, sides, new Span(along.to() - width, along.to())));
  }
}
