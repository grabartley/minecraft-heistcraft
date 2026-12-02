package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class CleanRunTest {

  @ParameterizedTest
  @CsvSource({
    "QUIET,false,ON",
    "STIRRING,false,SLIPPING",
    "ALARM,false,BLOWN",
    "FAILSAFE,false,BLOWN",
    "QUIET,true,BANKED",
    "ALARM,true,BANKED"
  })
  @DisplayName("a clean run follows the band until the player has banked it")
  void followsTheBand(final HeatBand band, final boolean banked, final CleanRun expected) {
    assertEquals(expected, CleanRun.of(band, banked));
  }

  @ParameterizedTest
  @EnumSource(CleanRun.class)
  @DisplayName("every clean run state has text on the heat panel")
  void hasText(final CleanRun state) {
    assertTrue(EnglishText.hasTextFor("heistcraft.hud.heat.clean." + state.key()));
  }

  @ParameterizedTest
  @EnumSource(HeatBand.class)
  @DisplayName("every band has text on the heat panel")
  void bandHasText(final HeatBand band) {
    assertTrue(EnglishText.hasTextFor("heistcraft.hud.heat.band." + band.asString()));
  }
}
