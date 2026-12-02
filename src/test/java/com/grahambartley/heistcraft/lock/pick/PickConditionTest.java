package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickConditionTest {

  @Test
  @DisplayName("a fresh pick is not worn, and a used one is")
  void knowsWhenItIsWorn() {
    assertFalse(new PickCondition(24, 24).isWorn());
    assertTrue(new PickCondition(23, 24).isWorn());
  }

  @Test
  @DisplayName("the fraction is what is left of the whole")
  void measuresWhatIsLeft() {
    assertEquals(0.5f, new PickCondition(5, 10).fraction());
  }

  @ParameterizedTest
  @CsvSource({"-1,10", "11,10", "0,0"})
  @DisplayName("a condition no pick could be in is refused")
  void refusesImpossibleConditions(final int left, final int total) {
    assertThrows(IllegalArgumentException.class, () -> new PickCondition(left, total));
  }
}
