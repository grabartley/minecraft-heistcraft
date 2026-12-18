package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BandsPart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final boolean bare = !(spec.get("material") instanceof String);
    final String material = Spec.text(spec, "material", "");
    final double thickness = Spec.number(spec, "thickness", size, 2);
    final double proud = Spec.number(spec, "proud", size, 0.3);
    final double tip = Spec.number(spec, "tip", size, 0);
    final Span along = along(spec, size);
    final boolean fromHinge = along.from() == 0;
    if (tip > 0 && "middle".equals(spec.get("side"))) {
      throw new IllegalArgumentException("A band from the middle has no far end to tip");
    }
    final Map<String, Object> studs = Spec.child(spec, "studs");
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final double at : Rule.numbers(spec.get("at"), size)) {
      final Span up = Span.around(at < 0 ? size.high() + at : at, thickness);
      if (!bare) {
        cubes.add(Cubes.through(material, proud, up, along));
      }
      if (!bare && tip > 0 && along.length() + tip < size.wide() && thickness > 2) {
        cubes.add(
            Cubes.through(
                material,
                proud,
                up.shrunk(1),
                fromHinge
                    ? new Span(along.to(), along.to() + tip)
                    : new Span(along.from() - tip, along.from())));
      }
      if (!studs.isEmpty()) {
        cubes.addAll(studs(studs, size, bare ? 0 : proud, up.centre(), along));
      }
    }
    return cubes;
  }

  static Span along(final Map<String, Object> spec, final LeafSize size) {
    final double asked = Spec.number(spec, "length", size, 1);
    final double length =
        Math.min(size.wide(), asked <= 1 ? Math.rint(asked * size.wide()) : asked);
    return switch (Spec.text(spec, "side", "hinge")) {
      case "hinge" -> new Span(0, length);
      case "handle" -> new Span(size.wide() - length, size.wide());
      case "middle" -> Span.around(size.wide() / 2, length);
      default ->
          throw new IllegalArgumentException(
              "A band runs from the hinge, the handle or the middle, not " + spec.get("side"));
    };
  }

  static List<Map<String, Object>> studs(
      final Map<String, Object> spec,
      final LeafSize size,
      final double base,
      final double centre,
      final Span along) {
    final Studs studs = Studs.of(spec, size);
    final double pitch =
        size.width() == LeafSize.WIDEST
            ? (double) LeafSize.CELL / Math.max(1, Math.rint(LeafSize.CELL / studs.spacing()))
            : studs.spacing();
    final int count = Math.max(1, (int) Math.rint(along.length() / pitch));
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      cubes.add(
          studs.at(base, centre, Studs.snapped(along.from() + along.length() * (i + 0.5) / count)));
    }
    return cubes;
  }
}
