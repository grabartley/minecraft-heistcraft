package com.grahambartley.heistcraft.animation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.animation.api.Clip;
import java.io.IOException;
import java.util.List;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PlayerClipAssetsTest {

  private static final double FULL_TURN = 360.0;
  private static final double CLOSE = 1.0e-6;

  @ParameterizedTest(name = "{1} in {0}")
  @CsvSource({
    "glass, cut, 2.0, true",
    "glass, lift, 0.6, false",
    "glass, smash, 0.5, false",
    "grappling_hook, fire, 0.25, false",
    "grappling_hook, ride, 1.0, true",
    "winch, turn, 1.0, true",
    "winch, jam, 2.0, true"
  })
  @DisplayName("each clip ships for both views at its length, and a loop ends where it starts")
  void eachClipShips(
      final String file, final String name, final double seconds, final boolean loops)
      throws IOException {
    final Clip clip = new Clip(Identifier.of(HeistCraft.MOD_ID, file), name);
    for (final JsonObject view : ShippedClips.bothViewsOf(clip)) {
      assertEquals(seconds, view.get("animation_length").getAsDouble());
      assertEquals(loops, view.has("loop") && view.get("loop").getAsBoolean());
      if (loops) {
        assertCloses(view);
      }
    }
  }

  private static void assertCloses(final JsonObject view) {
    for (final var bone : view.getAsJsonObject("bones").entrySet()) {
      for (final var channel : bone.getValue().getAsJsonObject().entrySet()) {
        if (channel.getValue() instanceof JsonObject keys) {
          assertSamePose(keys, bone.getKey() + " " + channel.getKey());
        }
      }
    }
  }

  private static void assertSamePose(final JsonObject keys, final String where) {
    final List<JsonElement> inOrder = List.copyOf(keys.asMap().values());
    final JsonArray first = valueOf(inOrder.getFirst());
    final JsonArray last = valueOf(inOrder.getLast());
    for (int axis = 0; axis < first.size(); axis++) {
      final double apart = last.get(axis).getAsDouble() - first.get(axis).getAsDouble();
      assertEquals(0.0, Math.IEEEremainder(apart, FULL_TURN), CLOSE, where);
    }
  }

  private static JsonArray valueOf(final JsonElement key) {
    return key instanceof JsonObject smooth ? smooth.getAsJsonArray("post") : key.getAsJsonArray();
  }
}
