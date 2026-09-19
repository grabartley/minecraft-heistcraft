package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickPuzzleTest {

  private static final PickPuzzle PUZZLE = new PickPuzzle(List.of(20, 55, 80), 5);

  @ParameterizedTest
  @CsvSource({
    "0, 20, true",
    "0, 25, true",
    "0, 15, true",
    "0, 26, false",
    "0, 14, false",
    "1, 55, true",
    "2, 80, true",
    "2, 20, false"
  })
  @DisplayName("a pin sets only within its own tolerance")
  void acceptsOnlyWithinTolerance(final int pin, final int position, final boolean accepted) {
    assertEquals(accepted, PUZZLE.accepts(pin, position));
  }

  @ParameterizedTest
  @CsvSource({"-1, 20", "3, 80", "99, 50"})
  @DisplayName("a pin the lock does not have never sets")
  void refusesAPinThatDoesNotExist(final int pin, final int position) {
    assertFalse(PUZZLE.accepts(pin, position));
  }

  @ParameterizedTest
  @CsvSource({"-2147483648", "-1", "101", "2147483647"})
  @DisplayName("a position off the track never sets a pin, however extreme the number")
  void refusesAPositionOffTheTrack(final int position) {
    assertFalse(PUZZLE.accepts(0, position));
  }

  @Test
  @DisplayName("the puzzle knows how many pins it holds")
  void countsItsPins() {
    assertEquals(3, PUZZLE.pins());
  }

  @Test
  @DisplayName("a lock with no pins is refused")
  void refusesAPinlessLock() {
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(List.of(), 5));
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(null, 5));
  }

  @Test
  @DisplayName("a set point off the track or a tolerance of nothing is refused")
  void refusesAnUnreachablePin() {
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(List.of(120), 5));
    assertThrows(
        IllegalArgumentException.class, () -> new PickPuzzle(Arrays.asList((Integer) null), 5));
    assertThrows(IllegalArgumentException.class, () -> new PickPuzzle(List.of(20), 0));
  }

  @Test
  @DisplayName("the set points cannot be changed after the server generated them")
  void holdsItsSetPointsImmutably() {
    assertThrows(UnsupportedOperationException.class, () -> PUZZLE.setPoints().set(0, 0));
    assertTrue(PUZZLE.accepts(0, 20));
  }
}
