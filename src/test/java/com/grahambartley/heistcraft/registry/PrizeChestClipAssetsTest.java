package com.grahambartley.heistcraft.registry;

import static com.grahambartley.heistcraft.registry.ModelFiles.cubesDrawnBy;
import static com.grahambartley.heistcraft.registry.ModelFiles.modelAt;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PrizeChestClipAssetsTest {

  private static final Path CLIPS =
      Path.of("src/main/resources/assets/heistcraft/animation/prize_chest.animation.json");
  private static final Path PROJECT = Path.of("tools/models/prize_chest_clips.bbmodel");
  private static final String MODELS = "heistcraft:block/";
  private static final double FULL_TURN = 360;
  private static final double CLOSE = 1.0e-6;

  @ParameterizedTest(name = "{0} takes {1} seconds")
  @CsvSource({"open, 1.5", "open_unique, 3", "ring, 4", "ring_unique, 1.5"})
  @DisplayName("each clip takes the time the design gives it")
  void lengths(final String name, final double seconds) throws IOException {
    assertEquals(seconds, clip(name).get("animation_length").getAsDouble());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"ring, 1", "ring_unique, 2"})
  @DisplayName("each ring makes one turn in its loop, about its upright axis and at a steady speed")
  void ringsTurnOnceAtASteadySpeed(final String name, final int rings) throws IOException {
    final JsonObject clip = clip(name);
    final double length = clip.get("animation_length").getAsDouble();
    final JsonObject bones = clip.getAsJsonObject("bones");
    assertEquals(rings, bones.size());
    for (final Map.Entry<String, JsonElement> bone : bones.entrySet()) {
      final JsonObject keys = bone.getValue().getAsJsonObject().getAsJsonObject("rotation");
      assertEquals(FULL_TURN, turned(keys.get("0.0"), keys.get(Double.toString(length))));
      for (final Map.Entry<String, JsonElement> key : keys.entrySet()) {
        assertEquals(
            FULL_TURN * Double.parseDouble(key.getKey()) / length,
            turned(keys.get("0.0"), key.getValue()),
            CLOSE,
            bone.getKey() + " at " + key.getKey());
      }
    }
  }

  private static double turned(final JsonElement from, final JsonElement to) {
    assertEquals(value(from).get(0), value(to).get(0));
    assertEquals(value(from).get(2), value(to).get(2));
    return Math.abs(value(to).get(1).getAsDouble() - value(from).get(1).getAsDouble());
  }

  @ParameterizedTest(name = "at {0} seconds")
  @ValueSource(doubles = {0.1, 0.45, 0.8, 1.1})
  @DisplayName(
      "the lid of a unique's chest is shut until each time the design gives a rattle, then jumps")
  void lidJumpsAtEachRattle(final double rattle) throws IOException {
    final JsonObject keys = lid("open_unique").getAsJsonObject("rotation");
    final List<Double> times =
        keys.keySet().stream().map(PrizeChestClipAssetsTest::seconds).sorted().toList();
    final int at = times.indexOf(rattle);
    assertEquals(0, value(keys.get(Double.toString(times.get(at - 1)))).get(0).getAsDouble());
    assertEquals(0, value(keys.get(Double.toString(rattle))).get(0).getAsDouble());
    assertTrue(value(keys.get(Double.toString(times.get(at + 1)))).get(0).getAsDouble() < 0);
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"open", "open_unique", "ring", "ring_unique"})
  @DisplayName("each clip has the keys of its Blockbench project")
  void clipsMatchTheirProject(final String name) throws IOException {
    final JsonObject bones = clip(name).getAsJsonObject("bones");
    int keys = 0;
    for (final JsonElement animator : animators(name)) {
      final JsonObject bone = animator.getAsJsonObject();
      for (final JsonElement element : bone.getAsJsonArray("keyframes")) {
        final JsonObject key = element.getAsJsonObject();
        final String channel = key.get("channel").getAsString();
        final JsonElement exported =
            bones
                .getAsJsonObject(bone.get("name").getAsString())
                .getAsJsonObject(channel)
                .get(Double.toString(key.get("time").getAsDouble()));
        assertEquals(key.get("interpolation").getAsString(), easing(exported));
        final JsonArray shipped = value(exported);
        final JsonObject point = key.getAsJsonArray("data_points").get(0).getAsJsonObject();
        final int mirrorX = "scale".equals(channel) ? 1 : -1;
        final int mirrorY = "rotation".equals(channel) ? -1 : 1;
        assertEquals(mirrorX * number(point, "x"), shipped.get(0).getAsDouble(), CLOSE);
        assertEquals(mirrorY * number(point, "y"), shipped.get(1).getAsDouble(), CLOSE);
        assertEquals(number(point, "z"), shipped.get(2).getAsDouble(), CLOSE);
        keys++;
      }
    }
    assertEquals(shippedKeys(bones), keys);
  }

  private static String easing(final JsonElement key) {
    return key.isJsonArray() ? "linear" : key.getAsJsonObject().get("lerp_mode").getAsString();
  }

  @ParameterizedTest(name = "{0} is {1}")
  @CsvSource({
    "chest, prize_chest",
    "lid, prize_chest_lid",
    "light, prize_chest_light",
    "ring, prize_chest_ring",
    "ring_second, prize_chest_ring_unique"
  })
  @DisplayName("each bone moves exactly the cubes its model is made of")
  void bonesHoldTheModels(final String bone, final String model) throws IOException {
    final JsonObject project = modelAt(PROJECT);
    final Set<String> held = new HashSet<>();
    for (final JsonElement child : node(project, bone).getAsJsonArray("children")) {
      if (child.isJsonPrimitive()) {
        held.add(child.getAsString());
      }
    }
    final List<String> moved =
        project.getAsJsonArray("elements").asList().stream()
            .map(JsonElement::getAsJsonObject)
            .filter(cube -> held.contains(cube.get("uuid").getAsString()))
            .map(PrizeChestClipAssetsTest::placed)
            .sorted()
            .toList();
    assertEquals(
        cubesDrawnBy(MODELS + model).stream()
            .map(PrizeChestClipAssetsTest::placed)
            .sorted()
            .toList(),
        moved);
  }

  @Test
  @DisplayName("the lid, the light and the item ride on the chest, as the props README says")
  void partsRideOnTheChest() throws IOException {
    final JsonObject project = modelAt(PROJECT);
    final Set<String> riders = new HashSet<>();
    for (final JsonElement child : node(project, "chest").getAsJsonArray("children")) {
      if (child.isJsonObject()) {
        riders.add(group(project, child.getAsJsonObject()).get("name").getAsString());
      }
    }
    assertEquals(Set.of("lid", "light", "item"), riders);
  }

  private static JsonObject node(final JsonObject project, final String name) {
    final Deque<JsonElement> open = new ArrayDeque<>(project.getAsJsonArray("outliner").asList());
    while (!open.isEmpty()) {
      final JsonElement next = open.pop();
      if (next.isJsonObject()) {
        final JsonObject node = next.getAsJsonObject();
        if (name.equals(group(project, node).get("name").getAsString())) {
          return node;
        }
        open.addAll(node.getAsJsonArray("children").asList());
      }
    }
    throw new AssertionError("no bone " + name);
  }

  private static JsonObject group(final JsonObject project, final JsonObject node) {
    return project.getAsJsonArray("groups").asList().stream()
        .map(JsonElement::getAsJsonObject)
        .filter(group -> group.get("uuid").equals(node.get("uuid")))
        .findFirst()
        .orElseThrow();
  }

  private static String placed(final JsonObject cube) {
    final double[] turn = new double[3];
    List<Double> about = List.of();
    if (cube.has("rotation") && cube.get("rotation").isJsonObject()) {
      final JsonObject rotation = cube.getAsJsonObject("rotation");
      turn["xyz".indexOf(rotation.get("axis").getAsString())] = rotation.get("angle").getAsDouble();
      about = numbers(rotation, "origin");
    } else if (cube.has("rotation")) {
      Arrays.setAll(turn, axis -> numbers(cube, "rotation").get(axis));
      about = numbers(cube, "origin");
    }
    if (Arrays.stream(turn).allMatch(angle -> angle == 0)) {
      return numbers(cube, "from") + " to " + numbers(cube, "to");
    }
    return numbers(cube, "from")
        + " to "
        + numbers(cube, "to")
        + " turned "
        + Arrays.toString(turn)
        + " about "
        + about;
  }

  private static List<Double> numbers(final JsonObject holder, final String key) {
    return holder.getAsJsonArray(key).asList().stream().map(JsonElement::getAsDouble).toList();
  }

  private static double number(final JsonObject point, final String axis) {
    return Double.parseDouble(point.get(axis).getAsString());
  }

  private static int shippedKeys(final JsonObject bones) {
    return bones.asMap().values().stream()
        .flatMap(bone -> bone.getAsJsonObject().asMap().values().stream())
        .mapToInt(channel -> channel.getAsJsonObject().size())
        .sum();
  }

  private static Collection<JsonElement> animators(final String name) throws IOException {
    return modelAt(PROJECT).getAsJsonArray("animations").asList().stream()
        .map(JsonElement::getAsJsonObject)
        .filter(animation -> name.equals(animation.get("name").getAsString()))
        .findFirst()
        .orElseThrow()
        .getAsJsonObject("animators")
        .asMap()
        .values();
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"open", "open_unique"})
  @DisplayName("each opening leaves the lid where the open lid's model is, so the swap is unseen")
  void openingsEndOnTheOpenModel(final String name) throws IOException {
    final JsonArray last = rotations(lid(name)).getLast();
    assertEquals(0, last.get(1).getAsDouble());
    assertEquals(0, last.get(2).getAsDouble());
    final double angle = Math.toRadians(-last.get(0).getAsDouble());
    final JsonObject project = modelAt(PROJECT);
    final List<Double> hinge = numbers(group(project, node(project, "lid")), "origin");
    assertEquals(
        cubesDrawnBy(MODELS + "prize_chest_lid_open").stream()
            .map(cube -> box(numbers(cube, "from"), numbers(cube, "to")))
            .sorted()
            .toList(),
        cubesDrawnBy(MODELS + "prize_chest_lid").stream()
            .map(
                cube ->
                    box(
                        swung(numbers(cube, "from"), hinge, angle),
                        swung(numbers(cube, "to"), hinge, angle)))
            .sorted()
            .toList());
  }

  private static List<Double> swung(
      final List<Double> corner, final List<Double> hinge, final double angle) {
    final double up = corner.get(1) - hinge.get(1);
    final double back = corner.get(2) - hinge.get(2);
    return List.of(
        corner.get(0),
        hinge.get(1) + up * Math.cos(angle) - back * Math.sin(angle),
        hinge.get(2) + up * Math.sin(angle) + back * Math.cos(angle));
  }

  private static String box(final List<Double> one, final List<Double> other) {
    final StringBuilder box = new StringBuilder();
    for (int axis = 0; axis < 3; axis++) {
      box.append(
          String.format(
              Locale.ROOT,
              "%.3f to %.3f, ",
              Math.min(one.get(axis), other.get(axis)),
              Math.max(one.get(axis), other.get(axis))));
    }
    return box.toString();
  }

  private static JsonObject lid(final String name) throws IOException {
    return clip(name).getAsJsonObject("bones").getAsJsonObject("lid");
  }

  private static List<JsonArray> rotations(final JsonObject bone) {
    final List<JsonArray> keys =
        bone.getAsJsonObject("rotation").entrySet().stream()
            .sorted(Map.Entry.comparingByKey((a, b) -> Double.compare(seconds(a), seconds(b))))
            .map(Map.Entry::getValue)
            .map(PrizeChestClipAssetsTest::value)
            .toList();
    assertTrue(keys.size() > 1);
    return keys;
  }

  private static double seconds(final String key) {
    return Double.parseDouble(key);
  }

  private static JsonArray value(final JsonElement key) {
    if (key.isJsonArray()) {
      return key.getAsJsonArray();
    }
    return key.getAsJsonObject().getAsJsonArray("post");
  }

  private static JsonObject clip(final String name) throws IOException {
    return modelAt(CLIPS).getAsJsonObject("animations").getAsJsonObject(name);
  }
}
