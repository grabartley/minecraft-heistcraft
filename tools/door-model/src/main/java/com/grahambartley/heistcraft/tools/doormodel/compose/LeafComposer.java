package com.grahambartley.heistcraft.tools.doormodel.compose;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LeafComposer {

  public static final String FLAP = "flap";
  public static final String FRONT = "front";
  public static final String HINGED = "hinged";

  private LeafComposer() {}

  public static List<Map<String, Object>> compose(
      final Map<String, Object> recipe, final LeafSize size) {
    return compose(recipe, size, parts(recipe, "parts"));
  }

  public static List<Map<String, Object>> flapped(
      final Map<String, Object> recipe, final LeafSize size, final int column) {
    final List<Map<String, Object>> parts = new ArrayList<>(parts(recipe, "parts"));
    for (final Map<String, Object> spec : parts(recipe, FLAP)) {
      final Map<String, Object> placed = new LinkedHashMap<>(spec);
      placed.put("column", column);
      parts.add(placed);
    }
    return compose(recipe, size, parts);
  }

  public static double front(final Map<String, Object> recipe) {
    final Object front = recipe.getOrDefault(FRONT, LeafFrame.of(recipe).front());
    if (!(front instanceof Number number)) {
      throw new IllegalArgumentException("A leaf's front is one number of pixels, not " + front);
    }
    return number.doubleValue();
  }

  public static boolean hinged(final Map<String, Object> recipe) {
    final boolean flat = LeafFrame.of(recipe) == LeafFrame.FLAT;
    final Object hinged = recipe.getOrDefault(HINGED, !flat);
    if (!(hinged instanceof Boolean answer)) {
      throw new IllegalArgumentException(
          "Whether a leaf is hinged is true or false, not " + hinged);
    }
    if (answer && flat) {
      throw new IllegalArgumentException("A leaf that lies flat turns to face its other leaf");
    }
    if (!answer && DyedLeaves.dyed(recipe)) {
      throw new IllegalArgumentException("A leaf with one hinge takes its dye as a tint, not dyes");
    }
    return answer;
  }

  public static boolean hasFlap(final Map<String, Object> recipe) {
    return recipe.containsKey(FLAP);
  }

  private static List<Map<String, Object>> compose(
      final Map<String, Object> recipe,
      final LeafSize size,
      final List<Map<String, Object>> parts) {
    final LeafLayout layout = LeafLayout.of(Spec.child(recipe, "layout"), size);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Map<String, Object> spec : parts) {
      if (Rule.number(spec.get("when"), size, 1) > 0) {
        cubes.addAll(LeafParts.of(Spec.text(spec, "part")).cubes(spec, layout));
      }
    }
    final double across = front(recipe) - Cubes.FRONT;
    final LeafFrame frame = LeafFrame.of(recipe);
    return Carving.carve(cubes).stream()
        .map(cube -> frame.lay(Cubes.across(cube, across)))
        .toList();
  }

  @SuppressWarnings("unchecked")
  private static List<Map<String, Object>> parts(
      final Map<String, Object> recipe, final String key) {
    return (List<Map<String, Object>>) recipe.getOrDefault(key, List.of());
  }
}
