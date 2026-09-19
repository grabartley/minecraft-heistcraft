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

  @ParameterizedTest
  @CsvSource({"100, 100", "150, 134", "255, 239", "400, 244", "0, 100"})
  @DisplayName("the pick is centred on the click and never drawn off the panel")
  void keepsThePickOnThePanel(final int pixel, final int expected) {
    assertEquals(expected, LockpickingLayout.pickLeft(pixel, 100, 32));
  }

  @Test
  @DisplayName("the pick never runs past either edge of the panel, wherever the click lands")
  void clampsThePickToBothEdges() {
    final int width = LockpickingSheet.PICK.region().width();
    for (int pixel = -50; pixel < 400; pixel++) {
      final int left = LockpickingLayout.pickLeft(pixel, 100, width);
      assertTrue(left >= 100, "the pick ran off the left edge at " + pixel);
      assertTrue(
          left + width <= 100 + LockpickingLayout.PANEL_WIDTH,
          "the pick ran off the right edge at " + pixel);
    }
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
