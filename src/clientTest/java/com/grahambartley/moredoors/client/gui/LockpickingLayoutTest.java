package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class LockpickingLayoutTest {

  static IntStream everyPinCount() {
    return IntStream.rangeClosed(PuzzleDifficulty.FEWEST_PINS, PuzzleDifficulty.MOST_PINS);
  }

  @Test
  @DisplayName("the panel is laid out at the size the sheet draws it")
  void matchesTheSheetsPanel() {
    assertEquals(LockpickingSheet.PANEL.region().width(), LockpickingLayout.PANEL_WIDTH);
    assertEquals(LockpickingSheet.PANEL.region().height(), LockpickingLayout.PANEL_HEIGHT);
  }

  @ParameterizedTest
  @MethodSource("everyPinCount")
  @DisplayName("every pin of every lock is drawn inside the keyway, left to right")
  void keepsEveryPinInsideTheKeyway(final int pins) {
    final int keywayLeft = LockpickingLayout.KEYWAY_X;
    final int keywayRight = keywayLeft + LockpickingSheet.KEYWAY.region().width();
    for (int pin = 0; pin < pins; pin++) {
      final int left = LockpickingLayout.pinX(pin, pins);
      assertTrue(left >= keywayLeft, "pin " + pin + " of " + pins + " sits left of the keyway");
      assertTrue(
          left + LockpickingSheet.PIN_UP.region().width() <= keywayRight,
          "pin " + pin + " of " + pins + " runs off the keyway");
      if (pin > 0) {
        assertTrue(left > LockpickingLayout.pinX(pin - 1, pins), "pins drawn out of order");
      }
    }
  }

  @ParameterizedTest
  @MethodSource("everyPinCount")
  @DisplayName("pointing at the middle of a pin picks that pin")
  void pointingAtAPinChoosesIt(final int pins) {
    final int halfPin = LockpickingSheet.PIN_UP.region().width() / 2;
    for (int pin = 0; pin < pins; pin++) {
      assertEquals(pin, LockpickingLayout.pinAt(LockpickingLayout.pinX(pin, pins) + halfPin, pins));
    }
  }

  @Test
  @DisplayName("pointing past either end of the keyway picks the end pin")
  void pointingPastTheEndsChoosesTheEndPins() {
    assertEquals(0, LockpickingLayout.pinAt(-500, 5));
    assertEquals(4, LockpickingLayout.pinAt(500, 5));
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "10, 3", "20, 6", "-1, 0", "40, 6"})
  @DisplayName("a pin rises with its lift and never past its travel")
  void raisesThePinWithItsLift(final int lift, final int expected) {
    assertEquals(expected, LockpickingLayout.pinRise(lift));
  }

  @Test
  @DisplayName("a pin only shivers once it is close to its shear line")
  void jittersOnlyWhenClose() {
    assertEquals(0, LockpickingLayout.jitter(0.2f, 0));
    assertEquals(1, LockpickingLayout.jitter(0.8f, 0));
    assertEquals(-1, LockpickingLayout.jitter(0.8f, 1));
  }

  @Test
  @DisplayName("the wrench turns further with more tension and shudders on a seized pin")
  void theWrenchShowsTheTension() {
    assertEquals(0.0f, LockpickingLayout.wrenchTurn(0, false, 0));
    assertTrue(
        LockpickingLayout.wrenchTurn(3, false, 0) > LockpickingLayout.wrenchTurn(2, false, 0));
    assertEquals(
        LockpickingLayout.MOST_TURN,
        LockpickingLayout.wrenchTurn(PuzzleDifficulty.MOST_TENSION, false, 0));
    assertEquals(
        LockpickingLayout.MOST_TURN,
        LockpickingLayout.wrenchTurn(PuzzleDifficulty.MOST_TENSION + 4, false, 0));
    assertTrue(
        LockpickingLayout.wrenchTurn(3, true, 0) != LockpickingLayout.wrenchTurn(3, true, 1));
  }

  @ParameterizedTest
  @CsvSource({"0.0, 0", "0.5, 76", "1.0, 152", "-2.0, 0", "3.0, 152"})
  @DisplayName("the strain bar fills with the strain and never past the bar")
  void fillsTheStrainBar(final float strain, final int expected) {
    assertEquals(expected, LockpickingLayout.strainWidth(strain));
  }

  @Test
  @DisplayName("the pick bends further the more it is strained, up to its limit")
  void bendsThePickUnderStrain() {
    assertEquals(0.0f, LockpickingLayout.pickBend(0.0f), 0.0f);
    assertEquals(-LockpickingLayout.MOST_BEND, LockpickingLayout.pickBend(5.0f));
  }

  @ParameterizedTest
  @MethodSource("everyPinCount")
  @DisplayName("the pick's tip sits under the middle of the pin it is on")
  void thePickTipSitsUnderItsPin(final int pins) {
    final int halfPin = LockpickingSheet.PIN_UP.region().width() / 2;
    for (int pin = 0; pin < pins; pin++) {
      assertEquals(
          LockpickingLayout.pinX(pin, pins) + halfPin,
          LockpickingLayout.pickLeft(pin, pins) + LockpickingLayout.PICK_TIP_X);
    }
  }

  @Test
  @DisplayName("the pick's tip rises with the pin it lifts")
  void thePickRisesWithTheLift() {
    assertEquals(
        LockpickingLayout.pickTop(0) - LockpickingLayout.pinRise(PuzzleDifficulty.LIFT_TOP),
        LockpickingLayout.pickTop(PuzzleDifficulty.LIFT_TOP));
  }
}
