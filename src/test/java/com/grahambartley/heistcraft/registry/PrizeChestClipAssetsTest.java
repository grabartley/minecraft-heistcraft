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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PrizeChestClipAssetsTest {

  private static final Path CLIPS =
      Path.of("src/main/resources/assets/heistcraft/animation/prize_chest.animation.json");
  private static final List<Double> HINGE = List.of(8.0, 8.0, 14.5);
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

  private static List<Double> numbers(final JsonObject holder, final String key) {
    return holder.getAsJsonArray(key).asList().stream().map(JsonElement::getAsDouble).toList();
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"open", "open_unique"})
  @DisplayName("each opening leaves the lid where the open lid's model is, so the swap is unseen")
  void openingsEndOnTheOpenModel(final String name) throws IOException {
    final JsonArray last = rotations(lid(name)).getLast();
    assertEquals(0, last.get(1).getAsDouble());
    assertEquals(0, last.get(2).getAsDouble());
    final double angle = Math.toRadians(-last.get(0).getAsDouble());
    assertEquals(
        cubesDrawnBy(MODELS + "prize_chest_lid_open").stream()
            .map(cube -> box(numbers(cube, "from"), numbers(cube, "to")))
            .sorted()
            .toList(),
        cubesDrawnBy(MODELS + "prize_chest_lid").stream()
            .map(
                cube -> box(swung(numbers(cube, "from"), angle), swung(numbers(cube, "to"), angle)))
            .sorted()
            .toList());
  }

  private static List<Double> swung(final List<Double> corner, final double angle) {
    final double up = corner.get(1) - HINGE.get(1);
    final double back = corner.get(2) - HINGE.get(2);
    return List.of(
        corner.get(0),
        HINGE.get(1) + up * Math.cos(angle) - back * Math.sin(angle),
        HINGE.get(2) + up * Math.sin(angle) + back * Math.cos(angle));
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
