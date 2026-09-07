package com.grahambartley.moredoors.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RefusalReasonTest {

  private static JsonObject englishTranslations() throws IOException {
    try (InputStream stream =
        RefusalReasonTest.class.getResourceAsStream("/assets/more-doors/lang/en_us.json")) {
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

  @ParameterizedTest
  @EnumSource(RefusalReason.class)
  @DisplayName("a refusal key is namespaced to this mod, so no other mod can collide with it")
  void refusalKeysAreNamespaced(final RefusalReason reason) {
    assertTrue(
        reason.translationKey().startsWith("more-doors."),
        reason + " uses " + reason.translationKey());
  }

  @Test
  @DisplayName("no two refusals share a key, so a player is never told the wrong reason")
  void refusalKeysAreDistinct() {
    assertEquals(
        RefusalReason.values().length,
        Arrays.stream(RefusalReason.values())
            .map(RefusalReason::translationKey)
            .distinct()
            .count());
  }
}
