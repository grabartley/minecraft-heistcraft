package com.grahambartley.heistcraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class EnglishText {

  private static final String ENGLISH_LANG = "/assets/heistcraft/lang/en_us.json";

  private EnglishText() {}

  public static JsonObject shipped() {
    try (InputStream stream =
        Objects.requireNonNull(
            EnglishText.class.getResourceAsStream(ENGLISH_LANG),
            "No language file at " + ENGLISH_LANG)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    } catch (final IOException ex) {
      throw new UncheckedIOException("Could not read " + ENGLISH_LANG, ex);
    }
  }

  public static boolean hasTextFor(final String translationKey) {
    final JsonObject translations = shipped();
    return translations.has(translationKey)
        && !translations.get(translationKey).getAsString().isBlank();
  }
}
