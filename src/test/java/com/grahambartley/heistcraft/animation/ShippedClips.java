package com.grahambartley.heistcraft.animation;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.shared.animation.api.Clip;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ShippedClips {

  private static final String FIRST_PERSON = ".first_person";

  private ShippedClips() {}

  public static List<JsonObject> bothViewsOf(final Clip clip) throws IOException {
    final JsonObject clips = inFileOf(clip);
    assertTrue(clips.has(clip.name()), clip.name());
    assertTrue(clips.has(clip.name() + FIRST_PERSON), clip.name() + FIRST_PERSON);
    return List.of(
        clips.getAsJsonObject(clip.name()), clips.getAsJsonObject(clip.name() + FIRST_PERSON));
  }

  private static JsonObject inFileOf(final Clip clip) throws IOException {
    final String path = "/assets/" + clip.file().getNamespace() + "/" + clip.file().getPath();
    try (InputStream file = ShippedClips.class.getResourceAsStream(path)) {
      assertNotNull(file, path);
      return JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8))
          .getAsJsonObject()
          .getAsJsonObject("animations");
    }
  }
}
