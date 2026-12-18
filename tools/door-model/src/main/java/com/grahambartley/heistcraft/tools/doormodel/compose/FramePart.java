package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class FramePart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final String stiles = Spec.text(spec, "stileMaterial", material);
    final double proud = Spec.number(spec, "proud", size, 0.3);
    final Span whole = new Span(0, size.high());
    final Span between = layout.openingAlong();
    final List<Map<String, Object>> cubes = new ArrayList<>();
    if (layout.stile() > 0) {
      cubes.add(Cubes.through(stiles, proud, whole, new Span(0, layout.stile())));
      cubes.add(
          Cubes.through(stiles, proud, whole, new Span(size.wide() - layout.stile(), size.wide())));
    }
    if (layout.bottomRail() > 0) {
      cubes.add(Cubes.through(material, proud, new Span(0, layout.bottomRail()), between));
    }
    if (layout.topRail() > 0) {
      cubes.add(
          Cubes.through(
              material, proud, new Span(size.high() - layout.topRail(), size.high()), between));
    }
    final Map<String, Object> studs = Spec.child(spec, "studs");
    if (!studs.isEmpty()) {
      cubes.addAll(studs(studs, layout, proud));
    }
    return cubes;
  }

  static List<Map<String, Object>> studs(
      final Map<String, Object> spec, final LeafLayout layout, final double base) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final double side = Spec.number(spec, "size", size, 1);
    final double proud = Spec.number(spec, "proud", size, 0.15);
    final double spacing = Spec.number(spec, "spacing", size, 6);
    final Span up = new Span(layout.bottomRail() / 2, size.high() - layout.topRail() / 2);
    final Span along = new Span(layout.stile() / 2, size.wide() - layout.stile() / 2);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final double y : spread(up, spacing)) {
      for (final double z : List.of(along.from(), along.to())) {
        cubes.addAll(
            Cubes.bothFaces(material, base, proud, Span.around(y, side), Span.around(z, side)));
      }
    }
    final List<Double> across = spread(along, spacing);
    for (final double z : across.subList(1, across.size() - 1)) {
      for (final double y : List.of(up.from(), up.to())) {
        cubes.addAll(
            Cubes.bothFaces(material, base, proud, Span.around(y, side), Span.around(z, side)));
      }
    }
    return cubes;
  }

  static List<Double> spread(final Span span, final double spacing) {
    final int gaps = Math.max(1, (int) Math.rint(span.length() / spacing));
    final List<Double> at = new ArrayList<>();
    for (int i = 0; i <= gaps; i++) {
      at.add(Math.rint((span.from() + span.length() * i / gaps) * 2) / 2);
    }
    return at;
  }
}
