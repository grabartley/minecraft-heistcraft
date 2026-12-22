package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GoreConfigTest {

  @Test
  @DisplayName("lost parts are on by default, for players too")
  void defaults() {
    assertEquals(new GoreConfig(true, true), GoreConfig.DEFAULT);
  }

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

  @Test
  @DisplayName("each wither changes only its own field")
  void withersKeepTheOtherField() {
    assertEquals(new GoreConfig(false, true), GoreConfig.DEFAULT.withDismembermentEnabled(false));
    assertEquals(new GoreConfig(true, false), GoreConfig.DEFAULT.withPlayersCanBeMaimed(false));
  }
}
