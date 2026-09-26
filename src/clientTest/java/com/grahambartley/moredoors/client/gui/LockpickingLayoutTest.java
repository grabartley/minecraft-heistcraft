package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.PinFeel;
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

  @ParameterizedTest
  @CsvSource({"0.0, 0", "0.5, 3", "1.0, 6", "-1.0, 0", "2.0, 6"})
  @DisplayName("a pin rises with the hold and never past its travel")
  void raisesThePinWithTheHold(final float settle, final int expected) {
    assertEquals(expected, LockpickingLayout.pinRise(settle));
  }

  @Test
  @DisplayName("the wrench turns further the closer the pick is to the pin")
  void turnsTheWrenchFurtherAsThePinBinds() {
    assertTrue(
        LockpickingLayout.wrenchTurn(PinFeel.COLD) < LockpickingLayout.wrenchTurn(PinFeel.WARM));
    assertTrue(
        LockpickingLayout.wrenchTurn(PinFeel.WARM) < LockpickingLayout.wrenchTurn(PinFeel.BINDING));
  }

  @ParameterizedTest
  @CsvSource({"0.0, 0", "1.0, 1", "-0.5, 0", "3.0, 1"})
  @DisplayName("the hold bar fills from empty to the whole fill sprite and no further")
  void fillsTheHoldBarWithinTheSprite(final float settle, final int wholeBars) {
    assertEquals(
        wholeBars * LockpickingSheet.TOLERANCE_FILL.region().width(),
        LockpickingLayout.holdWidth(settle));
  }
}
