package com.grahambartley.heistcraft.stealth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KnifeRulesTest {

  @ParameterizedTest(name = "unaware {0} takes {1}")
  @CsvSource({"false, 6", "true, 12"})
  @DisplayName("a knife deals 6, or 12 to an unaware target")
  void damage(final boolean unaware, final float damage) {
    assertEquals(damage, KnifeRules.damage(unaware));
  }

  @ParameterizedTest(name = "after {0} blocks, {1} are left")
  @CsvSource({"0, 20", "2, 18", "19.5, 0.5", "20, 0", "35, 0"})
  @DisplayName("a knife flies 20 blocks and no further")
  void rangeLeft(final double flown, final double left) {
    assertEquals(left, KnifeRules.rangeLeft(flown));
  }
}
