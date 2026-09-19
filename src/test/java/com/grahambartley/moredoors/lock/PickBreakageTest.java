package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PickBreakageTest {

  @ParameterizedTest
  @ValueSource(doubles = {0.0, 0.25, 0.5, 0.99})
  @DisplayName("a chance of nothing never breaks a pick, whatever the roll")
  void noChanceNeverBreaks(final double roll) {
    assertFalse(PickBreakage.breaks(0.0f, roll));
  }

  @ParameterizedTest
  @ValueSource(doubles = {0.0, 0.25, 0.5, 0.99})
  @DisplayName("a certain chance breaks a pick on every roll the game can produce")
  void certaintyAlwaysBreaks(final double roll) {
    assertTrue(PickBreakage.breaks(1.0f, roll));
  }

  @ParameterizedTest
  @CsvSource({
    "0.25,0.0,true",
    "0.25,0.24,true",
    "0.25,0.25,false",
    "0.25,0.9,false",
    "0.5,0.49,true",
    "0.5,0.5,false"
  })
  @DisplayName("a pick breaks exactly when the roll lands under the configured chance")
  void breaksOnARollUnderTheChance(final float chance, final double roll, final boolean expected) {
    assertEquals(expected, PickBreakage.breaks(chance, roll));
  }
}
