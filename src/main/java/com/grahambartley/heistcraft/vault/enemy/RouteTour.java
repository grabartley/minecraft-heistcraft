package com.grahambartley.heistcraft.vault.enemy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleBiFunction;

public final class RouteTour {

  private RouteTour() {}

  public static <T> List<T> order(
      final List<T> stops,
      final Comparator<T> stableOrder,
      final ToDoubleBiFunction<T, T> distance) {
    final List<T> left = new ArrayList<>(stops);
    left.sort(stableOrder);
    final List<T> tour = new ArrayList<>();
    while (!left.isEmpty()) {
      final T next = tour.isEmpty() ? left.getFirst() : nearest(left, tour.getLast(), distance);
      left.remove(next);
      tour.add(next);
    }
    return List.copyOf(tour);
  }

  public static int next(final int index, final int size) {
    return size == 0 ? 0 : (index + 1) % size;
  }

  private static <T> T nearest(
      final List<T> stops, final T from, final ToDoubleBiFunction<T, T> distance) {
    T best = stops.getFirst();
    for (final T stop : stops) {
      if (distance.applyAsDouble(from, stop) < distance.applyAsDouble(from, best)) {
        best = stop;
      }
    }
    return best;
  }
}
