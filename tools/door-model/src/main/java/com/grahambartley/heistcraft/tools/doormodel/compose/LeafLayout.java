package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public record LeafLayout(
    LeafSize size,
    double stile,
    double topRail,
    double bottomRail,
    List<Span> rails,
    List<Span> mullions) {

  public LeafLayout {
    rails = List.copyOf(rails);
    mullions = List.copyOf(mullions);
  }

  public static LeafLayout of(final Map<String, Object> spec, final LeafSize size) {
    final double stile = Rule.number(spec.get("stile"), size, 0);
    final double topRail = Rule.number(spec.get("topRail"), size, 0);
    final double bottomRail = Rule.number(spec.get("bottomRail"), size, 0);
    final LeafLayout frame = new LeafLayout(size, stile, topRail, bottomRail, List.of(), List.of());
    return new LeafLayout(
        size,
        stile,
        topRail,
        bottomRail,
        dividers(spec.get("rails"), size, frame.openingUp(), size.high()),
        dividers(spec.get("mullions"), size, frame.openingAlong(), size.wide()));
  }

  public Span openingAlong() {
    return new Span(stile, size.wide() - stile);
  }

  public Span openingUp() {
    return new Span(bottomRail, size.high() - topRail);
  }

  public Span rowsUp(final String which) {
    final List<Span> rows = between(openingUp(), rails);
    Span covered = null;
    for (int row = 0; row < rows.size(); row++) {
      if (Bay.matches(which, row, rows.size())) {
        covered =
            covered == null
                ? rows.get(row)
                : new Span(covered.from(), Math.max(covered.to(), rows.get(row).to()));
      }
    }
    if (covered == null) {
      throw new IllegalArgumentException("No " + which + " rows on a leaf " + size.id());
    }
    return covered;
  }

  public List<Bay> bays() {
    final List<Span> columns = between(openingAlong(), mullions);
    final List<Span> rows = between(openingUp(), rails);
    final List<Bay> bays = new ArrayList<>();
    for (int row = 0; row < rows.size(); row++) {
      for (int column = 0; column < columns.size(); column++) {
        bays.add(
            new Bay(columns.get(column), rows.get(row), column, row, columns.size(), rows.size()));
      }
    }
    return bays;
  }

  static List<Span> between(final Span opening, final List<Span> dividers) {
    final List<Span> gaps = new ArrayList<>();
    double from = opening.from();
    for (final Span divider : dividers) {
      gaps.add(new Span(from, divider.from()));
      from = divider.to();
    }
    gaps.add(new Span(from, opening.to()));
    return gaps;
  }

  @SuppressWarnings("unchecked")
  private static List<Span> dividers(
      final Object raw, final LeafSize size, final Span opening, final double whole) {
    if (raw == null) {
      return List.of();
    }
    final Map<String, Object> spec = (Map<String, Object>) raw;
    final double thickness = Rule.number(spec.get("thickness"), size, 2);
    final List<Double> centres = new ArrayList<>();
    if (spec.containsKey("at")) {
      for (final double at : Rule.numbers(spec.get("at"), size)) {
        centres.add(at < 0 ? whole + at : at);
      }
    } else {
      final int count = (int) Rule.number(spec.get("count"), size, 0);
      final double gap = (opening.length() - count * thickness) / (count + 1);
      for (int i = 0; i < count; i++) {
        centres.add(Math.rint(opening.from() + gap * (i + 1) + thickness * i + thickness / 2));
      }
    }
    final List<Span> spans = new ArrayList<>();
    for (final double centre : centres) {
      final Span span = Span.around(centre, thickness);
      if (span.from() <= opening.from() || span.to() >= opening.to()) {
        throw new IllegalArgumentException(
            "A divider at " + centre + " does not fit a leaf " + size.id());
      }
      spans.add(span);
    }
    spans.sort(Comparator.comparingDouble(Span::from));
    for (int i = 1; i < spans.size(); i++) {
      if (spans.get(i).from() < spans.get(i - 1).to()) {
        throw new IllegalArgumentException("Two dividers overlap on a leaf " + size.id());
      }
    }
    return spans;
  }
}
