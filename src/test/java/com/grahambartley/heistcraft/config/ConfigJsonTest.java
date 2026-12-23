package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigJsonTest {

  private static JsonObject parsed(final String json) {
    return JsonParser.parseString(json).getAsJsonObject();
  }

  @Test
  @DisplayName("a value of the right type is read")
  void readsAPresentValue() {
    assertEquals(7, ConfigJson.readInt(parsed("{\"a\":7}"), "a", 1));
    assertEquals(false, ConfigJson.readBoolean(parsed("{\"a\":false}"), "a", true));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"a\":\"7\"}", "{\"a\":true}", "{\"a\":null}", "{\"a\":[1]}"})
  @DisplayName("anything that is not a number falls back")
  void aBadNumberFallsBack(final String json) {
    assertEquals(1, ConfigJson.readInt(parsed(json), "a", 1));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"a\":\"true\"}", "{\"a\":3}", "{\"a\":null}", "{\"a\":{}}"})
  @DisplayName("anything that is not a flag falls back")
  void aBadFlagFallsBack(final String json) {
    assertEquals(true, ConfigJson.readBoolean(parsed(json), "a", true));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"a\":3}", "{\"a\":true}", "{\"a\":null}"})
  @DisplayName("anything that is not text falls back")
  void aBadStringFallsBack(final String json) {
    assertEquals("x", ConfigJson.readString(parsed(json), "a", "x"));
  }

  @Test
  @DisplayName("text is read")
  void readsText() {
    assertEquals("iron", ConfigJson.readString(parsed("{\"a\":\"iron\"}"), "a", "x"));
  }

  @Test
  @DisplayName("a missing section reads every value as its fallback")
  void aMissingObjectFallsBack() {
    assertNull(ConfigJson.readObject(parsed("{\"a\":3}"), "a"));
    assertNull(ConfigJson.readObject(null, "a"));
    assertEquals(1, ConfigJson.readInt(null, "a", 1));
  }

  @ParameterizedTest
  @ValueSource(strings = {"{}", "{\"a\":3}", "{\"a\":[]}", "{\"a\":[\"x\",null,{}]}"})
  @DisplayName("a list with nothing readable in it falls back")
  void aBadListFallsBack(final String json) {
    assertEquals(List.of(1, 2, 3), ConfigJson.readInts(parsed(json), "a", List.of(1, 2, 3)));
  }

  @Test
  @DisplayName("a short list keeps the fallback for the rest, and a long one is cut")
  void listsKeepTheirLength() {
    assertEquals(
        List.of(9, 2, 3), ConfigJson.readInts(parsed("{\"a\":[9]}"), "a", List.of(1, 2, 3)));
    assertEquals(List.of(9, 8), ConfigJson.readInts(parsed("{\"a\":[9,8,7]}"), "a", List.of(1, 2)));
  }
}
