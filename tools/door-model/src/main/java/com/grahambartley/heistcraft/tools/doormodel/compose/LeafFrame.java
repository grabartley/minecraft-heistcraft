package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public enum LeafFrame {
  STANDING(2, 1, 0, LeafSize.LOWEST_DOOR, Cubes.FRONT),
  FLAT(0, 2, 1, LeafSize.MIN_HEIGHT, LeafSize.CELL - Cubes.BACK);

  private static final Map<String, String> FLAT_FACES =
      Map.of(
          "west", "down",
          "east", "up",
          "down", "north",
          "up", "south",
          "north", "west",
          "south", "east");

  private final int along;
  private final int up;
  private final int depth;
  private final int lowest;
  private final double front;

  LeafFrame(final int along, final int up, final int depth, final int lowest, final double front) {
    this.along = along;
    this.up = up;
    this.depth = depth;
    this.lowest = lowest;
    this.front = front;
  }

  public static LeafFrame of(final Map<String, Object> recipe) {
    final Object flat = recipe.getOrDefault("flat", false);
    if (!(flat instanceof Boolean answer)) {
      throw new IllegalArgumentException("Whether a leaf lies flat is true or false, not " + flat);
    }
    return answer ? FLAT : STANDING;
  }

  public int along() {
    return along;
  }

  public int up() {
    return up;
  }

  public int depth() {
    return depth;
  }

  public double front() {
    return front;
  }

  public List<LeafSize> sizes() {
    return LeafSize.all(lowest);
  }

  public Map<String, Object> lay(final Map<String, Object> cube) {
    if (this == STANDING) {
      return cube;
    }
    final Map<String, Object> laid = new LinkedHashMap<>(cube);
    for (final String key : List.of("from", "to", "origin", "rotation")) {
      if (cube.get(key) != null) {
        final List<Object> point = Docs.list(cube.get(key));
        laid.put(key, new ArrayList<>(List.of(point.get(2), point.get(0), point.get(1))));
      }
    }
    if (cube.get("keep") instanceof List<?> faces) {
      laid.put("keep", faces.stream().map(FLAT_FACES::get).toList());
    }
    return laid;
  }
}
