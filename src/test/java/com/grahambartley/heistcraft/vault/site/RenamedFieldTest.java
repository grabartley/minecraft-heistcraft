package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RenamedFieldTest {

  private static final Codec<Integer> FIELD = RenamedField.of(Codec.INT, "now", "before").codec();

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"{\"now\":4}|4", "{\"before\":5}|5", "{\"now\":4,\"before\":5}|4"})
  @DisplayName("a field is read under its new name first, then its old one")
  void reads(final String saved, final int expected) {
    assertEquals(
        expected, FIELD.parse(JsonOps.INSTANCE, JsonParser.parseString(saved)).getOrThrow());
  }

  @Test
  @DisplayName("a field is written under its new name only")
  void writes() {
    assertEquals(
        JsonParser.parseString("{\"now\":4}"), FIELD.encodeStart(JsonOps.INSTANCE, 4).getOrThrow());
  }

  @Test
  @DisplayName("a field saved under neither name is an error")
  void missing() {
    assertTrue(FIELD.parse(JsonOps.INSTANCE, JsonParser.parseString("{}")).isError());
  }
}
