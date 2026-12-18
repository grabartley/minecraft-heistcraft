package com.grahambartley.heistcraft.tools.doormodel.compose;

import com.grahambartley.heistcraft.leaf.FlapColumn;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.TreeSet;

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
    return laid(recipe, carved(recipe, size, parts));
  }

  public static LeafSeams growth(final Map<String, Object> recipe, final LeafSize size) {
    return LeafSeams.of(
        carved(recipe, size, parts(recipe, "parts")),
        LeafLayout.of(Spec.child(recipe, "layout"), size),
        hasFlap(recipe) ? flapSeams() : Set.of());
  }

  private static Set<Integer> flapSeams() {
    final Set<Integer> seams = new TreeSet<>();
    for (final boolean rightward : List.of(true, false)) {
      final int column = FlapColumn.of(LeafSize.WIDEST, rightward);
      seams.add(column);
      seams.add(column + 1);
    }
    return seams;
  }

  public static List<Map<String, Object>> grown(
      final Map<String, Object> recipe,
      final LeafSize size,
      final OptionalInt rowSeam,
      final OptionalInt columnSeam) {
    List<Map<String, Object>> cubes = carved(recipe, size, parts(recipe, "parts"));
    if (rowSeam.isPresent()) {
      cubes = LeafSeams.stretched(cubes, LeafSeams.UP, rowSeam.getAsInt());
    }
    if (columnSeam.isPresent()) {
      cubes = LeafSeams.stretched(cubes, LeafSeams.ALONG, columnSeam.getAsInt());
    }
    return laid(recipe, cubes);
  }

  private static List<Map<String, Object>> carved(
      final Map<String, Object> recipe,
      final LeafSize size,
      final List<Map<String, Object>> parts) {
    final LeafLayout layout = LeafLayout.of(Spec.child(recipe, "layout"), size);
    final List<Map<String, Object>> cubes = new ArrayList<>();
    for (final Map<String, Object> spec : parts) {
      if (Rule.number(spec.get("when"), size, 1) > 0) {
        final LeafPart part = LeafParts.of(Spec.text(spec, "part"));
        for (final Map<String, Object> cube : part.cubes(spec, layout)) {
          cubes.add(part.stretches() ? cube : LeafSeams.fixed(cube));
        }
      }
    }
    return Carving.carve(cubes);
  }

  private static List<Map<String, Object>> laid(
      final Map<String, Object> recipe, final List<Map<String, Object>> cubes) {
    final double across = front(recipe) - Cubes.FRONT;
    final LeafFrame frame = LeafFrame.of(recipe);
    return cubes.stream().map(cube -> frame.lay(Cubes.across(cube, across))).toList();
  }

  @SuppressWarnings("unchecked")
  private static List<Map<String, Object>> parts(
      final Map<String, Object> recipe, final String key) {
    return (List<Map<String, Object>>) recipe.getOrDefault(key, List.of());
  }
}
