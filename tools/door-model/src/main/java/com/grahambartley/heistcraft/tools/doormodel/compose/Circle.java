package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.List;

final class Circle {

  record Band(Span up, double outer, double inner) {}

  private Circle() {}

  static List<Band> bands(final double centre, final double radius, final double inner) {
    final List<Band> bands = new ArrayList<>();
    for (double from = centre - radius; from < centre + radius - 1e-9; from++) {
      final double to = Math.min(from + 1, centre + radius);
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

  static List<Band> hidden(final List<Band> bands) {
    final List<Band> hidden = new ArrayList<>();
    for (final Band band : bands) {
      final Band last = hidden.isEmpty() ? null : hidden.get(hidden.size() - 1);
      if (last != null && last.inner() == band.inner()) {
        hidden.set(
            hidden.size() - 1,
            new Band(
                new Span(last.up().from(), band.up().to()),
                Math.min(last.outer(), band.outer()),
                band.inner()));
      } else {
        hidden.add(band);
      }
    }
    return hidden;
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
    return Math.min(Math.rint(Math.sqrt(radius * radius - reach * reach)), Math.floor(radius));
  }
}
