package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuardDutyTest {

  @ParameterizedTest
  @CsvSource({
    "QUIET,false,ROUTE",
    "QUIET,true,ROUTE",
    "STIRRING,false,ROUTE",
    "STIRRING,true,INVESTIGATE",
    "ALARM,false,HUNT",
    "ALARM,true,HUNT",
    "FAILSAFE,false,HUNT"
  })
  void followsTheBand(final HeatBand band, final boolean heard, final GuardDuty expected) {
    assertEquals(expected, GuardDuty.of(band, heard));
  }
}
