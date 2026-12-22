package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.awareness.Crime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxTakingsTest {

  @ParameterizedTest
  @CsvSource({
    "false,false,false,LOOTED",
    "false,false,true,LOOTED",
    "true,false,false,EXTRA_BOX",
    "false,true,false,TOP_PRIZE",
    "true,true,true,TOP_PRIZE"
  })
  @DisplayName("taking a box is the crime its rules name, the top prize first")
  void crimeOfABoxTaking(
      final boolean extraBox, final boolean topPrize, final boolean cleanRun, final Crime crime) {
    assertEquals(crime, BoxTakings.crimeOf(new BoxTakeRules(extraBox, topPrize, cleanRun)));
  }
}
