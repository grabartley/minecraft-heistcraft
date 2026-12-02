package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SightRulesTest {

  @ParameterizedTest
  @CsvSource({
    "10,0,false,false,true",
    "15,0,false,false,true",
    "17,0,false,false,false",
    "10,0,true,false,false",
    "7,0,true,false,true",
    "5,0,false,true,false",
    "2,0,false,true,true",
    "-5,0,false,false,false",
    "0,5,false,false,false",
    "5,3,false,false,true"
  })
  void seesWhatIsAheadAndInReach(
      final double x,
      final double z,
      final boolean sneaking,
      final boolean invisible,
      final boolean expected) {
    assertEquals(expected, SightRules.inView(1.0, 0.0, x, z, sneaking, invisible));
  }
}
