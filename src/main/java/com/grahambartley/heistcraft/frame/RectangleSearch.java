package com.grahambartley.heistcraft.frame;

import java.util.Optional;

public final class RectangleSearch {

  private RectangleSearch() {}

  public record Limits(int minWidth, int maxWidth, int minHeight, int maxHeight) {}

  public record Found(int start, int width, int height, int offCentre) {

    public int area() {
      return width * height;
    }

    boolean beats(final Found other) {
      if (area() != other.area()) {
        return area() > other.area();
      }
      if (width != other.width) {
        return width > other.width;
      }
      return offCentre < other.offCentre;
    }
  }

  public static Optional<Found> largest(
      final int[] heights, final int clickedColumn, final Limits limits) {
    final int reach = limits.maxWidth() - 1;
    Found best = null;
    for (int start = Math.max(0, clickedColumn - reach); start <= clickedColumn; start++) {
      int height = limits.maxHeight();
      final int lastEnd = Math.min(heights.length - 1, start + reach);
      for (int end = start; end <= lastEnd; end++) {
        height = Math.min(height, heights[end]);
        if (height < limits.minHeight()) {
          break;
        }
        if (end < clickedColumn || end - start + 1 < limits.minWidth()) {
          continue;
        }
        final Found candidate =
            new Found(start, end - start + 1, height, Math.abs(2 * clickedColumn - start - end));
        if (best == null || candidate.beats(best)) {
          best = candidate;
        }
      }
    }
    return Optional.ofNullable(best);
  }
}
