package com.grahambartley.heistcraft.vault.result;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeistBonusTest {

  @ParameterizedTest
  @CsvSource({
    "100, 15, 15",
    "20, 15, 3",
    "3, 15, 0",
    "4, 15, 1",
    "10, 15, 2",
    "9, 15, 1",
    "1, 50, 1",
    "0, 15, 0",
    "100, 0, 0",
    "2000000000, 100, 2000000000"
  })
  @DisplayName("a bonus is a share of the take, rounded to the nearest emerald")
  void rounded(final int taken, final int percent, final int emeralds) {
    assertEquals(
        new HeistBonus(BonusKind.PLAN, percent, emeralds),
        HeistBonus.on(taken, BonusKind.PLAN, percent));
  }
}
