package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class HandlePart implements LeafPart {

  private static final double RING = 2.5;
  private static final double LOCKBOX_HEIGHT = 1.5;
  private static final String MIDDLE = "middle";

  @Override
  public boolean stretches() {
    return false;
  }

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final String plate = Spec.text(spec, "plate", material);
    final double base = Spec.number(spec, "base", size, 0);
    final double y = y(spec, layout);
    final double z = size.wide() - Spec.number(spec, "inset", size, 3);
    final double scale = Spec.number(spec, "size", size, RING);
    return switch (Spec.text(spec, "kind")) {
      case "ring" -> ring(material, plate, base, y, z, scale / RING);
      case "bar" -> bar(material, plate, base, y, z, scale);
      case "knob" -> knob(material, plate, base, y, z, scale);
      case "lockbox" -> lockbox(material, plate, base, y, z, scale);
      default -> throw new IllegalArgumentException("No handle is a " + spec.get("kind"));
    };
  }

  static double y(final Map<String, Object> spec, final LeafLayout layout) {
    if (MIDDLE.equals(spec.get("y"))) {
      final double lift =
          "ring".equals(spec.get("kind"))
              ? Spec.number(spec, "size", layout.size(), RING) / RING
              : 0;
      return layout.size().high() / 2 + lift;
    }
    if (Rule.resolve(spec.get("y"), layout.size()) instanceof Map<?, ?> follow
        && follow.get("rail") instanceof Number rail) {
      if (rail.intValue() < 0 || rail.intValue() >= layout.rails().size()) {
        throw new IllegalArgumentException(
            "A handle follows rail "
                + rail
                + " but a leaf "
                + layout.size().id()
                + " has "
                + layout.rails().size());
      }
      return layout.rails().get(rail.intValue()).centre();
    }
    return Spec.number(spec, "y", layout.size(), 14);
  }

  static List<Map<String, Object>> ring(
      final String material,
      final String plate,
      final double base,
      final double y,
      final double z,
      final double unit) {
    final double lift = base + 0.3;
    final Span outer = Span.around(z, 2.5 * unit);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    cubes.addAll(
        Cubes.bothFaces(
            plate, base, 0.3, new Span(y - 3 * unit, y + 3 * unit), Span.around(z, 3 * unit)));
    cubes.addAll(Cubes.bothFaces(material, lift, 0.3, new Span(y - unit, y), outer));
    cubes.addAll(Cubes.bothFaces(material, lift, 0.3, new Span(y - 5 * unit, y - 4 * unit), outer));
    final Span sides = new Span(y - 4 * unit, y - unit);
    cubes.addAll(
        Cubes.bothFaces(
            material, lift, 0.3, sides, new Span(outer.from(), outer.from() + 0.5 * unit)));
    cubes.addAll(
        Cubes.bothFaces(material, lift, 0.3, sides, new Span(outer.to() - 0.5 * unit, outer.to())));
    return cubes;
  }

  static List<Map<String, Object>> bar(
      final String material,
      final String plate,
      final double base,
      final double y,
      final double z,
      final double length) {
    final Span up = Span.around(y, length);
    final Span along = Span.around(z, 1);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    cubes.addAll(Cubes.bothFaces(plate, base, 0.4, new Span(up.from(), up.from() + 1), along));
    cubes.addAll(Cubes.bothFaces(plate, base, 0.4, new Span(up.to() - 1, up.to()), along));
    cubes.addAll(Cubes.bothFaces(material, base + 0.4, 0.35, up, along));
    return cubes;
  }

  static List<Map<String, Object>> lockbox(
      final String material,
      final String plate,
      final double base,
      final double y,
      final double z,
      final double width) {
    final Span along = Span.around(z, width);
    final Span up = Span.around(y, Math.ceil(width * LOCKBOX_HEIGHT));
    final List<Map<String, Object>> cubes = new ArrayList<>();
    cubes.add(Cubes.through(plate, base, up, along));
    cubes.addAll(
        Cubes.bothFaces(
            material, base, 0.2, new Span(up.to() - 2, up.to() - 1), Span.around(z, 1)));
    cubes.addAll(
        Cubes.bothFaces(
            material, base, 0.55, Span.around(up.from() + 2, 1), Span.around(z, width - 1)));
    return cubes;
  }

  static List<Map<String, Object>> knob(
      final String material,
      final String plate,
      final double base,
      final double y,
      final double z,
      final double side) {
    final List<Map<String, Object>> cubes = new ArrayList<>();
    cubes.addAll(
        Cubes.bothFaces(plate, base, 0.2, Span.around(y, side + 1), Span.around(z, side + 1)));
    cubes.addAll(
        Cubes.bothFaces(material, base + 0.2, 0.55, Span.around(y, side), Span.around(z, side)));
    return cubes;
  }
}
