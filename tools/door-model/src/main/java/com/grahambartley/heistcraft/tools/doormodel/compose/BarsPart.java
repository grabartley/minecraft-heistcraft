package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BarsPart implements LeafPart {

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final double thickness = Spec.number(spec, "thickness", size, 1);
    final boolean upright =
        switch (Spec.text(spec, "direction", "up")) {
          case "up" -> true;
          case "across" -> false;
          default ->
              throw new IllegalArgumentException(
                  "Bars run up or across, not " + spec.get("direction"));
        };
    final String which = Spec.text(spec, "rows", "all");
    final List<Double> depth = Rule.numbers(spec.get("depth"), size);
    final double proud = Spec.number(spec, "proud", size, 0.3);
    final Span through =
        depth.size() == 2
            ? new Span(depth.get(0), depth.get(1))
            : new Span(Cubes.FRONT - proud, Cubes.BACK + proud);
    final Map<String, Object> caps = Spec.child(spec, "caps");
    final Map<String, Object> teeth = Spec.child(spec, "teeth");
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Bay bay : layout.bays()) {
      if (!bay.matches(which)) {
        continue;
      }
      final Span across = upright ? bay.along() : bay.up();
      final boolean capped = upright && !caps.isEmpty() && bay.up().to() >= size.high();
      final boolean toothed = upright && !teeth.isEmpty() && bay.row() == 0;
      final boolean grows =
          upright ? size.width() == LeafSize.WIDEST : size.height() == LeafSize.TALLEST;
      for (final double centre : centres(spec, size, across, thickness, grows)) {
        final Span bar = Span.around(centre, thickness);
        cubes.add(
            LeafSeams.run(
                upright
                    ? Cubes.cube(material, through, bay.up(), bar)
                    : Cubes.cube(material, through, bar, bay.along())));
        if (capped) {
          cubes.add(LeafSeams.run(cap(caps, size, centre)));
        }
        if (toothed) {
          cubes.add(LeafSeams.run(tooth(teeth, size, bay.up().from(), centre)));
        }
      }
    }
    return cubes;
  }

  static Map<String, Object> cap(
      final Map<String, Object> spec, final LeafSize size, final double centre) {
    final double side = Spec.number(spec, "size", size, 2);
    final double reach = side / Math.sqrt(2);
    return Cubes.turned(
        Cubes.through(
            Spec.text(spec, "material"),
            Spec.number(spec, "proud", size, 0.3),
            Span.around(Math.floor((size.high() - reach) * 100) / 100, side),
            Span.around(centre, side)),
        45);
  }

  static Map<String, Object> tooth(
      final Map<String, Object> spec, final LeafSize size, final double end, final double centre) {
    final double side = Spec.number(spec, "size", size, 2);
    if (end - side / Math.sqrt(2) < 0) {
      throw new IllegalArgumentException(
          "A tooth " + side + " across hangs below a leaf whose bars end " + end + " up");
    }
    return Cubes.turned(
        Cubes.through(
            Spec.text(spec, "material"),
            Spec.number(spec, "proud", size, 0.3),
            Span.around(end, side),
            Span.around(centre, side)),
        45);
  }

  static List<Double> centres(
      final Map<String, Object> spec,
      final LeafSize size,
      final Span across,
      final double thickness,
      final boolean grows) {
    final int count =
        spec.containsKey("spacing")
            ? (int) Math.rint(across.length() / Spec.number(spec, "spacing", size, 4)) - 1
            : (int) Spec.number(spec, "count", size, 1);
    if (count < 1) {
      throw new IllegalArgumentException("No bars fit a span of " + across.length());
    }
    final double gap = (across.length() - count * thickness) / (count + 1);
    if (gap < 0) {
      throw new IllegalArgumentException(count + " bars do not fit a span of " + across.length());
    }
    if (grows && spec.containsKey("spacing")) {
      return tiling(across, thickness, gap + thickness);
    }
    final List<Double> centres = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      centres.add(halfPixel(across.from() + gap * (i + 1) + thickness * i + thickness / 2));
    }
    return centres;
  }

  static List<Double> tiling(final Span across, final double thickness, final double pitch) {
    final double tiled = (double) LeafSize.CELL / Math.max(1, Math.rint(LeafSize.CELL / pitch));
    final int count = (int) Math.rint((across.length() + thickness) / tiled) - 1;
    if (count < 1 || (count - 1) * tiled + thickness > across.length()) {
      throw new IllegalArgumentException(
          "Bars " + tiled + " apart do not fit a span of " + across.length());
    }
    final double middle = (across.from() + across.to()) / 2;
    final List<Double> centres = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      centres.add(halfPixel(middle + (i - (count - 1) / 2.0) * tiled));
    }
    return centres;
  }

  private static double halfPixel(final double at) {
    return Math.rint(at * 2) / 2;
  }
}
