package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.moredoors.EnglishText;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LockSoundsTest {

  private static final String SOUNDS_FILE = "/assets/more-doors/sounds.json";
  private static final String SOUND_DIRECTORY = "/assets/more-doors/sounds/";

  private static JsonObject shippedSounds() {
    try (InputStream stream =
        Objects.requireNonNull(
            LockSoundsTest.class.getResourceAsStream(SOUNDS_FILE),
            "No sound definitions at " + SOUNDS_FILE)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    } catch (final IOException ex) {
      throw new UncheckedIOException("Could not read " + SOUNDS_FILE, ex);
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"block.door.lock", "block.door.unlock", "block.door.rattle"})
  @DisplayName("every lock sound the mod plays is defined and ships an audio file to play")
  void everySoundIsDefinedAndShipped(final String name) {
    final JsonObject definitions = shippedSounds();
    assertTrue(definitions.has(name), "No sound definition for " + name);

    final JsonObject definition = definitions.getAsJsonObject(name);
    assertEquals(1, definition.getAsJsonArray("sounds").size());
    final String path =
        definition.getAsJsonArray("sounds").get(0).getAsString().replace("more-doors:", "");
    assertTrue(
        LockSoundsTest.class.getResource(SOUND_DIRECTORY + path + ".ogg") != null,
        "No audio file shipped at " + SOUND_DIRECTORY + path + ".ogg");
  }

  @ParameterizedTest
  @ValueSource(strings = {"block.door.lock", "block.door.unlock", "block.door.rattle"})
  @DisplayName("every lock sound has an English subtitle for players who read them")
  void everySoundHasAnEnglishSubtitle(final String name) {
    final String subtitle = shippedSounds().getAsJsonObject(name).get("subtitle").getAsString();
    assertTrue(EnglishText.hasTextFor(subtitle), "No shipped text for " + subtitle);
  }

  @Test
  @DisplayName("the sound names the mod registers are the names the definitions file declares")
  void theNamesMatchTheDefinitions() {
    assertEquals("block.door.lock", LockSounds.LOCK_NAME);
    assertEquals("block.door.unlock", LockSounds.UNLOCK_NAME);
    assertEquals("block.door.rattle", LockSounds.RATTLE_NAME);
  }
}
