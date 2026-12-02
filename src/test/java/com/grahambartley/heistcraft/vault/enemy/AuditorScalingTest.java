package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AuditorScalingTest {

  private static final double CLOSE = 0.001;

  @ParameterizedTest
  @CsvSource({
    "0,1,0.0",
    "100,1,150.0",
    "256,1,384.0",
    "9999,1,384.0",
    "0,2,100.0",
    "100,2,325.0",
    "0,5,400.0",
    "0,9,400.0",
    "-4,1,0.0"
  })
  void healthGrowsWithStolenGoodsAndParty(
      final int stolen, final int players, final double expected) {
    assertEquals(expected, AuditorScaling.bonusHealth(stolen, players), CLOSE);
  }

  @ParameterizedTest
  @CsvSource({"0,0.0", "100,4.0", "256,10.24", "9999,10.24"})
  void damageGrowsWithStolenGoods(final int stolen, final double expected) {
    assertEquals(expected, AuditorScaling.bonusDamage(stolen), CLOSE);
  }
}
