package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LootRollScaleTest {

  @ParameterizedTest
  @CsvSource({
    "4,100,0.5,4",
    "4,200,0.5,8",
    "4,25,0.5,1",
    "1,25,0.9,1",
    "3,150,0.4,5",
    "3,150,0.6,4",
    "0,400,0.5,0"
  })
  void scalesRollsAndNeverDropsAPoolToNothing(
      final float rolls, final int percent, final float chance, final int expected) {
    assertEquals(expected, LootRollScale.scaled(rolls, percent, chance));
  }

  @ParameterizedTest
  @CsvSource({
    "4,100,0.0,4",
    "4,75,0.0,3",
    "3,50,0.4,2",
    "3,50,0.6,1",
    "1,45,0.4,1",
    "1,45,0.5,0",
    "0,75,0.0,0"
  })
  void aFractionOfAShareIsTheChanceOfOneMore(
      final float amount, final int percent, final float chance, final int expected) {
    assertEquals(expected, LootRollScale.shared(amount, percent, chance));
  }
}
