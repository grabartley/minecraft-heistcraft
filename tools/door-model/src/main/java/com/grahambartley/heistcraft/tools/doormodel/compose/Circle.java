package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;

final class Circle {

  record Band(Span up, double outer, double inner) {}

  private Circle() {}

  static List<Band> bands(
      final double centre, final double radius, final double inner, final double step) {
    final List<Band> bands = new ArrayList<>();
    for (double from = centre - radius; from < centre + radius - 1e-9; from += step) {
      final double to = Math.min(from + step, centre + radius);
      final double reach = Math.abs((from + to) / 2 - centre);
      final double outer = half(radius, reach);
      final double hollow = reach < inner ? half(inner, reach) : 0;
      final Band last = bands.isEmpty() ? null : bands.get(bands.size() - 1);
      if (last != null && last.outer() == outer && last.inner() == hollow) {
        bands.set(bands.size() - 1, new Band(new Span(last.up().from(), to), outer, hollow));
      } else {
        bands.add(new Band(new Span(from, to), outer, hollow));
      }
    }
    return bands;
  }

  static List<Span> across(final Band band, final double along) {
    if (band.inner() == 0) {
      return List.of(Span.around(along, 2 * band.outer()));
    }
    return List.of(
        new Span(along - band.outer(), along - band.inner()),
        new Span(along + band.inner(), along + band.outer()));
  }

  private static double half(final double radius, final double reach) {
    return Math.rint(Math.sqrt(radius * radius - reach * reach) * 2) / 2;
  }
}
