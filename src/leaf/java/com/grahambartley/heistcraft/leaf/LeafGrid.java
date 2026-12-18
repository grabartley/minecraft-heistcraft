package com.grahambartley.heistcraft.leaf;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public record LeafGrid(Map<String, LeafGrid.Size> sizes, int widest, int tallest) {

  public static final String SIZES = "sizes";
  public static final String LEFT = "left";
  public static final String RIGHT = "right";
  public static final String HINGED = "hinged";
  public static final String FLAP = "flap";
  public static final String GROW = "grow";
  public static final String ROWS = "rows";
  public static final String COLUMNS = "columns";
  public static final String DYES = "dyes";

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

  public static LeafGrid parse(final String style, final JsonObject json) {
    final List<String> hinges =
        !json.has(HINGED) || json.get(HINGED).getAsBoolean() ? List.of(LEFT, RIGHT) : List.of(LEFT);
    final JsonObject all = json.getAsJsonObject(SIZES);
    if (all == null) {
      throw new JsonParseException("The leaves of " + style + " list their " + SIZES);
    }
    final Map<String, Size> sizes = new HashMap<>();
    for (final Map.Entry<String, JsonElement> size : all.entrySet()) {
      final JsonObject named = size.getValue().getAsJsonObject();
      final JsonObject flap = named.getAsJsonObject(FLAP);
      final JsonObject grow = named.getAsJsonObject(GROW);
      final int[] sides = parsedSides(size.getKey());
      final String leaf = "Leaf " + size.getKey() + " of " + style;
      final Map<String, List<String>> cells = new HashMap<>();
      final Map<String, List<String>> flaps = new HashMap<>();
      final Map<String, Map<String, String>> grown = new HashMap<>();
      for (final String hinge : hinges) {
        cells.put(hinge, names(named, hinge, sides[0] * sides[1], leaf));
        if (flap != null) {
          flaps.put(hinge, names(flap, hinge, sides[0], leaf));
        }
        if (grow != null) {
          grown.put(hinge, grown(grow, hinge, leaf));
        }
      }
      final LeafGrowth growth =
          grow == null ? LeafGrowth.NONE : new LeafGrowth(seams(grow, ROWS), seams(grow, COLUMNS));
      sizes.put(size.getKey(), new Size(cells, flaps, growth, grown));
    }
    return of(sizes);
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

  private static int[] parsedSides(final String size) {
    try {
      return sides(size);
    } catch (final IllegalArgumentException e) {
      throw new JsonParseException(e.getMessage(), e);
    }
  }

  private static List<String> names(
      final JsonObject hinges, final String hinge, final int count, final String leaf) {
    final JsonArray names = hinges.getAsJsonArray(hinge);
    if (names == null || names.size() != count) {
      throw new JsonParseException(leaf + " needs one piece per cell on each hinge");
    }
    final List<String> grid = new ArrayList<>(names.size());
    names.forEach(name -> grid.add(name.getAsString()));
    return List.copyOf(grid);
  }

  private static List<List<Integer>> seams(final JsonObject grow, final String axis) {
    final JsonArray panels = grow.getAsJsonArray(axis);
    if (panels == null) {
      throw new JsonParseException("A leaf that grows lists its " + axis + " seams");
    }
    final List<List<Integer>> seams = new ArrayList<>();
    for (final JsonElement panel : panels) {
      final List<Integer> seam = new ArrayList<>();
      panel.getAsJsonArray().forEach(at -> seam.add(at.getAsInt()));
      if (seam.isEmpty()) {
        throw new JsonParseException("A panel that grows has at least one seam");
      }
      seams.add(List.copyOf(seam));
    }
    return List.copyOf(seams);
  }

  private static Map<String, String> grown(
      final JsonObject grow, final String hinge, final String leaf) {
    final JsonObject names = grow.getAsJsonObject(hinge);
    if (names == null) {
      throw new JsonParseException(leaf + " needs grown pieces on each hinge");
    }
    final Map<String, String> grown = new HashMap<>();
    names.entrySet().forEach(name -> grown.put(name.getKey(), name.getValue().getAsString()));
    return Map.copyOf(grown);
  }
}
