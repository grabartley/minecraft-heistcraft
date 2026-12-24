package com.grahambartley.heistcraft.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PrizeChestClipAssetsTest {

  private static final Path CLIPS =
      Path.of("src/main/resources/assets/heistcraft/animation/prize_chest.animation.json");
  private static final Path PROJECT = Path.of("tools/models/prize_chest_clips.bbmodel");
  private static final Path MODELS = Path.of("src/main/resources/assets/heistcraft/models/block");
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
  @DisplayName("each ring makes one turn in its loop, about one axis and at a steady speed")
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
    double turned = 0;
    for (int axis = 0; axis < 3; axis++) {
      turned += Math.abs(value(to).get(axis).getAsDouble() - value(from).get(axis).getAsDouble());
    }
    return turned;
  }

  @ParameterizedTest(name = "at {0} seconds")
  @ValueSource(doubles = {0.1, 0.45, 0.8, 1.1})
  @DisplayName("the lid of a unique's chest is shut until each rattle in its sound, then jumps")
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
        final JsonArray shipped =
            value(
                bones
                    .getAsJsonObject(bone.get("name").getAsString())
                    .getAsJsonObject(channel)
                    .get(Double.toString(key.get("time").getAsDouble())));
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

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {"prize_chest", "prize_chest_lid", "prize_chest_ring", "prize_chest_light"})
  @DisplayName("the clips move the same cubes the models are made of")
  void projectHoldsTheModels(final String model) throws IOException {
    final Set<String> cubes = new HashSet<>();
    for (final JsonElement cube : read(PROJECT).getAsJsonArray("elements")) {
      cubes.add(corners(cube.getAsJsonObject()));
    }
    for (final JsonElement cube :
        read(MODELS.resolve(model + ".json")).getAsJsonArray("elements")) {
      assertTrue(cubes.contains(corners(cube.getAsJsonObject())), cube::toString);
    }
  }

  private static String corners(final JsonObject cube) {
    return Stream.of("from", "to")
        .flatMap(corner -> cube.getAsJsonArray(corner).asList().stream())
        .map(JsonElement::getAsDouble)
        .toList()
        .toString();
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
    return read(PROJECT).getAsJsonArray("animations").asList().stream()
        .map(JsonElement::getAsJsonObject)
        .filter(animation -> name.equals(animation.get("name").getAsString()))
        .findFirst()
        .orElseThrow()
        .getAsJsonObject("animators")
        .asMap()
        .values();
  }

  @Test
  @DisplayName("both openings leave the lid at the same angle, so the open model fits after either")
  void bothOpeningsEndAlike() throws IOException {
    final JsonArray ordinary = rotations(lid("open")).getLast();
    assertEquals(ordinary, rotations(lid("open_unique")).getLast());
    assertEquals(90, Math.abs(ordinary.get(0).getAsDouble()));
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
    return read(CLIPS).getAsJsonObject("animations").getAsJsonObject(name);
  }

  private static JsonObject read(final Path file) throws IOException {
    return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
  }
}
