package com.grahambartley.heistcraft.vault.heat;

import static com.grahambartley.heistcraft.config.ConfigFixtures.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.VaultConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeatBandTest {

  @ParameterizedTest
  @CsvSource({
    "0,QUIET",
    "24,QUIET",
    "25,STIRRING",
    "59,STIRRING",
    "60,ALARM",
    "89,ALARM",
    "90,FAILSAFE",
    "100,FAILSAFE"
  })
  @DisplayName("the default bands are the ones the PRD states")
  void defaults(final int heat, final HeatBand expected) {
    assertEquals(expected, HeatBand.of(heat, VaultConfig.DEFAULT));
  }

  @Test
  @DisplayName("bands follow the configured heat")
  void configured() {
    final VaultConfig config =
        with(
                VaultConfig.HEAT_STIRRING,
                10,
                VaultConfig.HEAT_ALARM,
                30,
                VaultConfig.HEAT_FAILSAFE,
                50)
            .vaults();
    assertEquals(HeatBand.STIRRING, HeatBand.of(10, config));
    assertEquals(HeatBand.ALARM, HeatBand.of(30, config));
    assertEquals(HeatBand.FAILSAFE, HeatBand.of(50, config));
  }

  @ParameterizedTest
  @CsvSource({"QUIET,0", "STIRRING,25", "ALARM,60", "FAILSAFE,90"})
  @DisplayName("the floor of a band sits inside that band")
  void floors(final HeatBand band, final int floor) {
    assertEquals(floor, HeatBand.floorOf(band, VaultConfig.DEFAULT));
    assertEquals(band, HeatBand.of(floor, VaultConfig.DEFAULT));
  }

  @Test
  @DisplayName("bands rank from quiet to failsafe")
  void ranks() {
    assertTrue(HeatBand.ALARM.atLeast(HeatBand.ALARM));
    assertTrue(HeatBand.FAILSAFE.atLeast(HeatBand.ALARM));
    assertFalse(HeatBand.STIRRING.atLeast(HeatBand.ALARM));
  }

  @ParameterizedTest
  @CsvSource({"QUIET,quiet", "FAILSAFE,failsafe"})
  @DisplayName("a band names its block state in lower case")
  void names(final HeatBand band, final String name) {
    assertEquals(name, band.asString());
  }
}
