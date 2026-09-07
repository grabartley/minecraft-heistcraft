package com.grahambartley.moredoors.frame;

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

class RefusalReasonTest {

  private static final String ENGLISH_LANG = "/assets/more-doors/lang/en_us.json";

  private static JsonObject englishTranslations() throws IOException {
    try (InputStream stream =
        Objects.requireNonNull(
            RefusalReasonTest.class.getResourceAsStream(ENGLISH_LANG),
            "No language file at " + ENGLISH_LANG)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    }
  }

  @ParameterizedTest
  @EnumSource(RefusalReason.class)
  @DisplayName("every refusal a player can be shown has English text to show them")
  void everyRefusalHasEnglishText(final RefusalReason reason) throws IOException {
    final JsonObject translations = englishTranslations();

    assertTrue(
        translations.has(reason.translationKey()),
        reason + " has no entry for " + reason.translationKey());
    assertTrue(
        !translations.get(reason.translationKey()).getAsString().isBlank(),
        reason + " has blank text");
  }
}
