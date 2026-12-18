package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuardDutyTest {

  @ParameterizedTest
  @CsvSource({
    "QUIET,false,false,ROUTE",
    "QUIET,true,false,ROUTE",
    "STIRRING,false,false,ROUTE",
    "STIRRING,true,false,INVESTIGATE",
    "ALARM,false,false,HUNT",
    "ALARM,true,false,HUNT",
    "FAILSAFE,false,false,HUNT",
    "QUIET,false,true,INVESTIGATE",
    "STIRRING,false,true,INVESTIGATE",
    "ALARM,false,true,HUNT",
    "FAILSAFE,true,true,HUNT"
  })
  void followsTheBandAndAnyLure(
      final HeatBand band, final boolean heard, final boolean lured, final GuardDuty expected) {
    assertEquals(expected, GuardDuty.of(band, heard, lured));
  }
}
