package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PinFeelTest {

  @ParameterizedTest
  @CsvSource({
    "0, 8, BINDING",
    "8, 8, BINDING",
    "9, 8, WARM",
    "24, 8, WARM",
    "25, 8, COLD",
    "100, 8, COLD"
  })
  @DisplayName("the pick feels colder the further it sits from the pin")
  void readsTheDistanceAsAFeel(final int distance, final int tolerance, final PinFeel expected) {
    assertEquals(expected, PinFeel.at(distance, tolerance));
  }

  @Test
  @DisplayName("a tighter lock has a narrower warm band, so a hard metal gives less away")
  void aTighterLockGivesLessAway() {
    assertEquals(PinFeel.WARM, PinFeel.at(12, 8));
    assertEquals(PinFeel.COLD, PinFeel.at(12, 3));
  }
}
