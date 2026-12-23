package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GetawayRulesTest {

  @ParameterizedTest(name = "luck {0}, quiet run {1}, rolled with {2}")
  @CsvSource({"0.0,false,0.0", "0.0,true,1.0", "2.0,true,3.0", "-1.0,false,-1.0"})
  @DisplayName("a quiet run rolls the getaway with extra luck")
  void aQuietRunAddsLuck(final float luck, final boolean quietRun, final float rolled) {
    assertEquals(rolled, GetawayRules.luck(luck, quietRun));
  }
}
