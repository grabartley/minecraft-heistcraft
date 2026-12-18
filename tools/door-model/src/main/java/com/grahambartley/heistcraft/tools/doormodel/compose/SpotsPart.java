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
  public boolean stretches() {
    return false;
  }

  @Override
  public List<Map<String, Object>> cubes(final Map<String, Object> spec, final LeafLayout layout) {
    final LeafSize size = layout.size();
    final String material = Spec.text(spec, "material");
    final double proud = Spec.number(spec, "proud", size, 0.2);
    final double smallest = Spec.number(spec, "smallest", size, 1);
    if (smallest <= 0) {
      throw new IllegalArgumentException("The smallest spot has a radius above 0, not " + smallest);
    }
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Disc disc : discs(spots(Rule.resolve(spec.get("at"), size)), layout, smallest)) {
      for (final Circle.Band band : Circle.bands(disc.up(), disc.radius(), 0)) {
        for (final Span row : Circle.across(band, disc.along())) {
          cubes.addAll(Cubes.bothFaces(material, 0, proud, band.up(), row));
        }
      }
    }
    return cubes;
  }

  static List<Disc> discs(
      final List<double[]> spots, final LeafLayout layout, final double smallest) {
    final Span along = layout.openingAlong();
    final Span up = layout.openingUp();
    final double side = Math.min(along.length(), up.length());
    for (double scale = 1; ; scale *= SHRINK) {
      final List<Disc> discs = new ArrayList<>();
      boolean atSmallest = true;
      for (final double[] spot : spots) {
        final double across = Math.rint(spot[2] * scale * side) / 2;
        atSmallest &= across <= smallest;
        final double radius = Math.max(smallest, across);
        discs.add(new Disc(up.at(spot[1], radius), along.at(spot[0], radius), radius));
      }
      if (apart(discs)) {
        return discs;
      }
      if (atSmallest) {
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

  static List<double[]> spots(final Object raw) {
    if (raw == null) {
      return List.of();
    }
    final List<double[]> spots = Spec.tuples(raw, 3, "a spot of [along, up, across]");
    for (final double[] spot : spots) {
      if (spot[2] <= 0 || spot[2] > 1) {
        throw new IllegalArgumentException(
            "A spot is across a share of the opening above 0 and at most 1, not " + spot[2]);
      }
    }
    return spots;
  }
}
