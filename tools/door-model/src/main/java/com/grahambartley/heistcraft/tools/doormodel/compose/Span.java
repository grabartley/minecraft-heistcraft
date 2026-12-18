package com.grahambartley.heistcraft.tools.doormodel.compose;

public record Span(double from, double to) {

  public Span {
    if (to < from) {
      throw new IllegalArgumentException("A span cannot end before it starts: " + from + " " + to);
    }
  }

  public static Span around(final double centre, final double thickness) {
    return new Span(centre - thickness / 2, centre + thickness / 2);
  }

  public double length() {
    return to - from;
  }

  public double centre() {
    return (from + to) / 2;
  }

  public double at(final double share, final double margin) {
    final double at = Math.rint((from + length() * share) * 2) / 2;
    return Math.max(from + margin, Math.min(to - margin, at));
  }

  public Span shrunk(final double by) {
    return new Span(from + by, to - by);
  }
}
