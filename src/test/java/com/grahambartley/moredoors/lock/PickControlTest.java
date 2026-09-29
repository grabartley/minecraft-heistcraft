package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickControlTest {

  @ParameterizedTest
  @CsvSource({"-3,-1,-9,0,0,0", "2,3,11,2,3,11", "99,99,99,7,7,20"})
  @DisplayName("whatever a client sends is pulled back inside the lock")
  void clampsEveryValue(
      final int pin,
      final int tension,
      final int lift,
      final int expectedPin,
      final int expectedTension,
      final int expectedLift) {
    assertEquals(
        new PickControl(expectedPin, expectedTension, expectedLift),
        new PickControl(pin, tension, lift));
  }

  @Test
  @DisplayName("the pick starts slack and resting")
  void startsSlackAndResting() {
    assertTrue(PickControl.RESTING.isSlack());
    assertFalse(PickControl.RESTING.isLifting());
    assertFalse(new PickControl(0, 1, 0).isSlack());
    assertTrue(new PickControl(0, 1, 1).isLifting());
  }
}
