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
  private static final String GORE_ENGLISH_LANG = "/assets/gb_gore/lang/en_us.json";

  private EnglishText() {}

  public static JsonObject shipped() {
    return read(ENGLISH_LANG);
  }

  private static JsonObject read(final String file) {
    try (InputStream stream =
        Objects.requireNonNull(
            EnglishText.class.getResourceAsStream(file), "No language file at " + file)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    } catch (final IOException ex) {
      throw new UncheckedIOException("Could not read " + file, ex);
    }
  }

  public static boolean hasTextFor(final String translationKey) {
    return hasTextFor(shipped(), translationKey)
        || hasTextFor(read(GORE_ENGLISH_LANG), translationKey);
  }

  private static boolean hasTextFor(final JsonObject translations, final String translationKey) {
    return translations.has(translationKey)
        && !translations.get(translationKey).getAsString().isBlank();
  }
}
