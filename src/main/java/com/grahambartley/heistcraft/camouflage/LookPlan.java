package com.grahambartley.heistcraft.camouflage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class LookPlan {

  private LookPlan() {}

  public interface Surroundings<T> {
    Optional<T> firstJamb(int row);

    Optional<T> lastJamb(int row);

    Optional<T> lintel(int column);
  }

  public static <T> LookGrid<T> plan(
      final int width, final int height, final Surroundings<T> around, final T fallback) {
    final List<Taken<T>> taken = new ArrayList<>();
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < height; row++) {
        final int thisColumn = column;
        final int thisRow = row;
        copied(width, height, around, column, row)
            .ifPresent(look -> taken.add(new Taken<>(thisColumn, thisRow, look)));
      }
    }
    final List<T> cells = new ArrayList<>(width * height);
    for (int column = 0; column < width; column++) {
      for (int row = 0; row < height; row++) {
        cells.add(closest(taken, column, row).orElse(fallback));
      }
    }
    return new LookGrid<>(width, height, cells);
  }

  private static <T> Optional<T> copied(
      final int width,
      final int height,
      final Surroundings<T> around,
      final int column,
      final int row) {
    final Optional<T> lintel = row == height - 1 ? around.lintel(column) : Optional.empty();
    if (lintel.isPresent()) {
      return lintel;
    }
    final int toFirst = column + 1;
    final int toLast = width - column;
    if (toFirst < toLast) {
      return around.firstJamb(row);
    }
    if (toLast < toFirst) {
      return around.lastJamb(row);
    }
    return around.firstJamb(row).or(() -> around.lastJamb(row));
  }

  private static <T> Optional<T> closest(
      final List<Taken<T>> taken, final int column, final int row) {
    return taken.stream()
        .min(
            Comparator.<Taken<T>>comparingInt(cell -> cell.stepsTo(column, row))
                .thenComparingInt(cell -> Math.abs(cell.row() - row)))
        .map(Taken::look);
  }

  private record Taken<T>(int column, int row, T look) {

    int stepsTo(final int otherColumn, final int otherRow) {
      return Math.abs(column - otherColumn) + Math.abs(row - otherRow);
    }
  }
}
