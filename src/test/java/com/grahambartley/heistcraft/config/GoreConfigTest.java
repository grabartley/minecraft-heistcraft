package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GoreConfigTest {

  @ParameterizedTest
  @CsvSource({
    "true, true, true, true",
    "true, true, false, true",
    "true, false, true, false",
    "true, false, false, true",
    "false, true, true, false",
    "false, true, false, false",
    "false, false, true, false",
    "false, false, false, false"
  })
  @DisplayName("players need both settings on and mobs only the first")
  void whoMayLoseParts(
      final boolean dismemberment,
      final boolean players,
      final boolean isPlayer,
      final boolean allowed) {
    assertEquals(allowed, new GoreConfig(dismemberment, players).allowsLostParts(isPlayer));
  }
}
