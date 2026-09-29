package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockPinTest {

  @ParameterizedTest
  @CsvSource({"1,false,true", "2,false,false", "3,false,false", "4,true,false", "0,false,true"})
  @DisplayName("a pin binds only between the lightest and heaviest tension it takes")
  void bindsInsideItsSweetSpot(final int tension, final boolean seizes, final boolean slips) {
    final LockPin pin = new LockPin(10, 2, 3);

    assertEquals(seizes, pin.seizesUnder(tension));
    assertEquals(slips, pin.slipsUnder(tension));
  }

  @ParameterizedTest
  @CsvSource({"6,1,2", "14,1,2", "10,0,2", "10,3,2", "10,1,6"})
  @DisplayName("a pin whose shear line or sweet spot the lock cannot reach is refused")
  void refusesAPinNobodyCouldSet(final int shearLine, final int lightest, final int heaviest) {
    assertThrows(IllegalArgumentException.class, () -> new LockPin(shearLine, lightest, heaviest));
  }
}
