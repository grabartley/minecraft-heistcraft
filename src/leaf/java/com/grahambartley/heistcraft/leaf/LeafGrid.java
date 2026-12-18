package com.grahambartley.heistcraft.leaf;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public record LeafGrid(Map<String, LeafGrid.Size> sizes, int widest, int tallest) {

  public record Size(
      Map<String, List<String>> cells,
      Map<String, List<String>> flaps,
      LeafGrowth growth,
      Map<String, Map<String, String>> grown) {

    public Size {
      cells = Map.copyOf(cells);
      flaps = Map.copyOf(flaps);
      grown = Map.copyOf(grown);
    }
  }

  public LeafGrid {
    sizes = Map.copyOf(sizes);
  }

  public static LeafGrid of(final Map<String, Size> sizes) {
    int widest = 0;
    int tallest = 0;
    for (final String size : sizes.keySet()) {
      final int[] sides = sides(size);
      widest = Math.max(widest, sides[0]);
      tallest = Math.max(tallest, sides[1]);
    }
    return new LeafGrid(sizes, widest, tallest);
  }

  public static int[] sides(final String size) {
    final String[] sides = size.split("x", -1);
    try {
      if (sides.length == 2) {
        return new int[] {Integer.parseInt(sides[0]), Integer.parseInt(sides[1])};
      }
    } catch (final NumberFormatException e) {
      throw new IllegalArgumentException("A leaf size is width x height, not " + size, e);
    }
    throw new IllegalArgumentException("A leaf size is width x height, not " + size);
  }

  public Optional<String> piece(
      final int leafWidth, final int height, final int column, final int row, final String hinge) {
    if (column < 0 || column >= leafWidth || row < 0 || row >= height) {
      return Optional.empty();
    }
    final int width = Math.min(leafWidth, widest);
    final int high = Math.min(height, tallest);
    final Size size = sizes.get(width + "x" + high);
    if (size == null) {
      return Optional.empty();
    }
    final Optional<LeafGrowth.Place> across =
        LeafGrowth.place(column, leafWidth, width, size.growth().columns());
    final Optional<LeafGrowth.Place> up = LeafGrowth.place(row, height, high, size.growth().rows());
    if (across.isEmpty() || up.isEmpty()) {
      return Optional.empty();
    }
    if (!across.get().grown() && !up.get().grown()) {
      return at(size.cells().get(hinge), up.get().index() * width + across.get().index());
    }
    return Optional.ofNullable(size.grown().get(hinge))
        .map(names -> names.get(across.get().token() + "," + up.get().token()));
  }

  public Optional<String> flap(
      final int leafWidth, final int height, final int column, final String hinge) {
    if (column < 0 || column >= leafWidth) {
      return Optional.empty();
    }
    final int width = Math.min(leafWidth, widest);
    final Size size = sizes.get(width + "x" + Math.min(height, tallest));
    if (size == null) {
      return Optional.empty();
    }
    return LeafGrowth.place(column, leafWidth, width, size.growth().columns())
        .filter(place -> !place.grown())
        .flatMap(place -> at(size.flaps().get(hinge), place.index()));
  }

  public Stream<String> names() {
    return sizes.values().stream()
        .flatMap(
            size ->
                Stream.of(
                        size.cells().values().stream().flatMap(List::stream),
                        size.flaps().values().stream().flatMap(List::stream),
                        size.grown().values().stream().flatMap(cells -> cells.values().stream()))
                    .flatMap(names -> names))
        .distinct()
        .sorted();
  }

  private static Optional<String> at(final List<String> names, final int cell) {
    if (names == null || cell < 0 || cell >= names.size()) {
      return Optional.empty();
    }
    return Optional.of(names.get(cell));
  }
}
