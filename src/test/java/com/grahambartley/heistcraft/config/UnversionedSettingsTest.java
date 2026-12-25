package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class UnversionedSettingsTest {

  @Test
  @DisplayName("a list of crew shares is named by crew size, and the rest of the section is kept")
  void crewSharesAreNamedBySize() {
    assertEquals(
        json("{'heists': {'crewShareScale': {'1': 99, '2': 76}, 'markSeconds': 61}}"),
        read("{'heists': {'crewShareScale': [99, 76], 'markSeconds': 61}}"));
  }

  @ParameterizedTest(name = "shown {0}")
  @CsvSource({"true,false", "false,true"})
  @DisplayName("a hint that was already shown is not wanted again")
  void theHintIsWantedUntilShown(final boolean shown, final boolean wanted) {
    assertEquals(
        json("{'showSettingsHint': " + wanted + ", 'heatHud': false}"),
        read("{'configScreenHintShown': " + shown + ", 'heatHud': false}"));
  }

  @ParameterizedTest(name = "{0} is read as {1}")
  @CsvSource({
    "20.7,20",
    "0.9,0",
    "-3.5,-3",
    "20.0,20",
    "20,20",
    "1e999999999,1e999999999",
    "1e-999999999,0"
  })
  @DisplayName("a fraction is dropped from a number, wherever it was saved")
  void aFractionIsDropped(final String saved, final String read) {
    final String file = "{'a': %1$s, 'b': {'c': {'d': %1$s}}, 'e': [%1$s]}";

    assertEquals(json(file.formatted(read)), read(file.formatted(saved)));
  }

  @ParameterizedTest
  @ValueSource(strings = {"1e2147483649", "1e-2147483648"})
  @DisplayName("a number too extreme to work out is kept as text, which no number setting takes")
  void anUnreadableNumberIsKeptAsText(final String saved) {
    assertEquals(json("{'a': '" + saved + "'}"), read("{'a': " + saved + "}"));
  }

  @Test
  @DisplayName("a hint flag that is not a switch is dropped")
  void aBrokenHintFlagIsDropped() {
    assertEquals(json("{}"), read("{'configScreenHintShown': 'yes'}"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "{}",
        "{'heists': 3}",
        "{'heists': {'crewMaxSize': 5}}",
        "{'heists': {'crewShareScale': {'1': 90}}}",
        "{'locks': {'pickDurations': {'gold': 41}}}"
      })
  @DisplayName("everything else is left as it was saved")
  void everythingElseIsKept(final String file) {
    assertEquals(json(file), read(file));
  }

  @Test
  @DisplayName("the file that was read is not changed")
  void theFileIsNotChanged() {
    final String saved = "{'configScreenHintShown': true, 'heists': {'crewShareScale': [99]}}";
    final JsonObject file = json(saved);

    UnversionedSettings.read(file);

    assertEquals(json(saved), file);
  }

  private static JsonObject read(final String file) {
    return UnversionedSettings.read(json(file)).orElseThrow();
  }

  private static JsonObject json(final String text) {
    return JsonParser.parseString(text.replace('\'', '"')).getAsJsonObject();
  }
}
