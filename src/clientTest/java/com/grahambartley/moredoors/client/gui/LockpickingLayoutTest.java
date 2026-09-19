package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockpickingLayoutTest {

  @Test
  @DisplayName("the panel is laid out at the size the sheet draws it")
  void matchesTheSheetsPanel() {
    assertEquals(LockpickingSheet.PANEL.region().width(), LockpickingLayout.PANEL_WIDTH);
    assertEquals(LockpickingSheet.PANEL.region().height(), LockpickingLayout.PANEL_HEIGHT);
  }

  @ParameterizedTest
  @CsvSource({"0, 0, 0", "1, 4, 38", "2, 4, 76", "4, 4, 152", "5, 4, 152", "0, 0, 0"})
  @DisplayName("the tolerance bar fills in step with the pins that are set")
  void fillsWithThePinsSet(final int pinsSet, final int pins, final int expected) {
    assertEquals(expected, LockpickingLayout.fillWidth(pinsSet, pins));
  }

  @Test
  @DisplayName("a lock with no pins fills nothing rather than dividing by zero")
  void fillsNothingForAPinlessLock() {
    assertEquals(0, LockpickingLayout.fillWidth(3, 0));
  }

  @Test
  @DisplayName("every pin is drawn inside the keyway rather than off the side of it")
  void keepsEveryPinInsideTheKeyway() {
    final int keywayLeft = LockpickingLayout.KEYWAY_X;
    final int keywayRight = keywayLeft + LockpickingSheet.KEYWAY.region().width();
    for (int pin = 0; pin < 5; pin++) {
      final int left = LockpickingLayout.pinX(pin);
      assertTrue(left >= keywayLeft, "pin " + pin + " sits left of the keyway");
      assertTrue(
          left + LockpickingSheet.PIN_UP.region().width() <= keywayRight,
          "pin " + pin + " runs off the keyway");
    }
  }
}
