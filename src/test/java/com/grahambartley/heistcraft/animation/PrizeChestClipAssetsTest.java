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
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PrizeChestClipAssetsTest {

  private static final Path CLIPS =
      Path.of("src/main/resources/assets/heistcraft/animation/prize_chest.animation.json");
  private static final double FULL_TURN = 360;

  @ParameterizedTest(name = "{0} takes {1} seconds")
  @CsvSource({"open, 1.5", "open_unique, 3", "ring, 4", "ring_unique, 1.5"})
  @DisplayName("each clip takes the time the design gives it")
  void lengths(final String name, final double seconds) throws IOException {
    assertEquals(seconds, clip(name).get("animation_length").getAsDouble());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"ring, 1", "ring_unique, 2"})
  @DisplayName("each ring makes exactly one turn in its loop, about one axis")
  void ringsTurnOnce(final String name, final int rings) throws IOException {
    final JsonObject bones = clip(name).getAsJsonObject("bones");
    assertEquals(rings, bones.size());
    for (final Map.Entry<String, JsonElement> bone : bones.entrySet()) {
      final List<JsonArray> keys = rotations(bone.getValue().getAsJsonObject());
      double turned = 0;
      for (int axis = 0; axis < 3; axis++) {
        turned +=
            Math.abs(
                keys.getLast().get(axis).getAsDouble() - keys.getFirst().get(axis).getAsDouble());
      }
      assertEquals(FULL_TURN, turned, bone.getKey());
    }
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
    return JsonParser.parseString(Files.readString(CLIPS))
        .getAsJsonObject()
        .getAsJsonObject("animations")
        .getAsJsonObject(name);
  }
}
