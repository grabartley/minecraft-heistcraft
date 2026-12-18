package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class SpotsPart implements LeafPart {

  static final double GAP = 1;
  static final double SHRINK = 0.9;

  record Disc(double up, double along, double radius) {

    boolean clearOf(final Disc other) {
      return Math.hypot(up - other.up, along - other.along) >= radius + other.radius + GAP;
    }
  }

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final double proud = Spec.number(spec, "proud", size, 0.2);
    final double step = Spec.number(spec, "step", size, 1);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Disc disc : discs(spots(Rule.resolve(spec.get("at"), size)), layout)) {
      for (final PortholePart.Band band : PortholePart.bands(disc.up(), disc.radius(), 0, step)) {
        cubes.addAll(
            Cubes.bothFaces(
                material, 0, proud, band.up(), Span.around(disc.along(), 2 * band.outer())));
      }
    }
    return cubes;
  }

  static List<Disc> discs(final List<double[]> spots, final LeafLayout layout) {
    final Span along = layout.openingAlong();
    final Span up = layout.openingUp();
    final double side = Math.min(along.length(), up.length());
    for (double scale = 1; ; scale *= SHRINK) {
      final List<Disc> discs = new ArrayList<>();
      boolean smallest = true;
      for (final double[] spot : spots) {
        final double across = Math.rint(spot[2] * scale * side) / 2;
        smallest &= across <= 1;
        final double radius = Math.max(1, across);
        discs.add(new Disc(inside(up, spot[1], radius), inside(along, spot[0], radius), radius));
      }
      if (apart(discs)) {
        return discs;
      }
      if (smallest) {
        throw new IllegalArgumentException(
            "Spots overlap even at their smallest on a "
                + layout.size().width()
                + "x"
                + layout.size().height()
                + " leaf");
      }
    }
  }

  static boolean apart(final List<Disc> discs) {
    for (int i = 0; i < discs.size(); i++) {
      for (int j = i + 1; j < discs.size(); j++) {
        if (!discs.get(i).clearOf(discs.get(j))) {
          return false;
        }
      }
    }
    return true;
  }

  static double inside(final Span span, final double share, final double radius) {
    final double at = Math.rint((span.from() + span.length() * share) * 2) / 2;
    return Math.max(span.from() + radius, Math.min(span.to() - radius, at));
  }

  static List<double[]> spots(final Object raw) {
    return raw == null ? List.of() : Spec.tuples(raw, 3, "a spot of [along, up, across]");
  }
}
