package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class BoundsViolationTest {

  private static final String ENGLISH_LANG = "/assets/more-doors/lang/en_us.json";

  private static JsonObject englishTranslations() throws IOException {
    try (InputStream stream =
        Objects.requireNonNull(
            BoundsViolationTest.class.getResourceAsStream(ENGLISH_LANG),
            "No language file at " + ENGLISH_LANG)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    }
  }

  @ParameterizedTest
  @EnumSource(BoundsViolation.class)
  @DisplayName("every rejection an operator can be shown has English text to show them")
  void everyViolationHasEnglishText(final BoundsViolation violation) throws IOException {
    final JsonObject translations = englishTranslations();

    assertTrue(
        translations.has(violation.translationKey()),
        violation + " has no entry for " + violation.translationKey());
    assertTrue(
        !translations.get(violation.translationKey()).getAsString().isBlank(),
        violation + " has blank text");
  }
}
