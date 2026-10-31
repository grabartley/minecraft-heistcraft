package com.grahambartley.moredoors.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeatRulesTest {

  @ParameterizedTest
  @CsvSource({"10,100,10", "10,50,5", "10,500,50", "1,10,1", "4,10,1"})
  @DisplayName("gain scales with the setting and never falls to nothing")
  void gained(final int amount, final int percent, final int expected) {
    assertEquals(expected, HeatRules.gained(amount, percent));
  }

  @ParameterizedTest
  @CsvSource({"0,5,5", "98,5,100", "100,1,100", "2147483647,5,100"})
  @DisplayName("raised heat stays within the scale")
  void raised(final int heat, final int gain, final int expected) {
    assertEquals(expected, HeatRules.raised(heat, gain));
  }

  @ParameterizedTest
  @CsvSource({
    "QUIET,false,true",
    "QUIET,true,true",
    "STIRRING,false,true",
    "STIRRING,true,false",
    "ALARM,false,false",
    "ALARM,true,false",
    "FAILSAFE,false,false"
  })
  @DisplayName("heat cools while quiet, and while stirring with no Bellringer running")
  void cools(final HeatBand band, final boolean running, final boolean expected) {
    assertEquals(expected, HeatRules.cools(band, running));
  }

  @ParameterizedTest
  @CsvSource({"100,2", "50,1", "500,10", "0,0"})
  @DisplayName("cooling scales with its setting")
  void coolingTenths(final int percent, final int expected) {
    assertEquals(expected, HeatRules.coolingTenths(percent));
  }

  @ParameterizedTest
  @CsvSource({"0,0,0", "9,0,9", "10,1,0", "27,2,7"})
  @DisplayName("tenths split into whole heat and a remainder")
  void splitsTenths(final int tenths, final int whole, final int left) {
    assertEquals(whole, HeatRules.wholeHeat(tenths));
    assertEquals(left, HeatRules.tenthsLeft(tenths));
  }

  @ParameterizedTest
  @CsvSource({
    "6000,0,5,false,true",
    "5999,0,5,false,false",
    "6000,0,5,true,false",
    "1200,0,1,false,true"
  })
  @DisplayName("heat resets only once nobody has been inside for the whole wait")
  void resets(
      final long now,
      final long last,
      final int minutes,
      final boolean inside,
      final boolean expected) {
    assertEquals(expected, HeatRules.resets(now, last, minutes, inside));
  }
}
