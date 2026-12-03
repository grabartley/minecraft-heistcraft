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
    return Spec.text(spec, "side", "hinge").equals("handle")
        ? new Span(size.wide() - length, size.wide())
        : new Span(0, length);
  }

  static List<Map<String, Object>> studs(
      final Map<String, Object> spec,
      final LeafSize size,
      final double base,
      final double centre,
      final Span along) {
    final String material = Spec.text(spec, "material");
    final double side = Spec.number(spec, "size", size, 1);
    final double proud = Spec.number(spec, "proud", size, 0.15);
    final double spacing = Spec.number(spec, "spacing", size, 6);
    final int count = Math.max(1, (int) Math.rint(along.length() / spacing));
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      final double at = Math.rint((along.from() + along.length() * (i + 0.5) / count) * 2) / 2;
      cubes.addAll(
          Cubes.bothFaces(material, base, proud, Span.around(centre, side), Span.around(at, side)));
    }
    return cubes;
  }
}
