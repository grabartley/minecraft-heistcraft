package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DutchDoorStateTest {

  private static Stream<Arguments> clicks() {
    return Stream.of(
        Arguments.of(DutchDoorState.CLOSED, true, DutchDoorState.UPPER_OPEN),
        Arguments.of(DutchDoorState.UPPER_OPEN, true, DutchDoorState.CLOSED),
        Arguments.of(DutchDoorState.OPEN, true, DutchDoorState.CLOSED),
        Arguments.of(DutchDoorState.CLOSED, false, DutchDoorState.OPEN),
        Arguments.of(DutchDoorState.UPPER_OPEN, false, DutchDoorState.OPEN),
        Arguments.of(DutchDoorState.OPEN, false, DutchDoorState.CLOSED));
  }

  @ParameterizedTest(name = "{0}, upper clicked {1}")
  @MethodSource("clicks")
  @DisplayName("a click moves the door as the Dutch door table says")
  void aClickFollowsTheTable(
      final DutchDoorState from, final boolean upper, final DutchDoorState to) {
    assertEquals(to, from.afterClicking(upper));
  }

  @Test
  @DisplayName("an open lower part means the whole door is open, whatever the upper part reads")
  void anOpenLowerPartIsAFullyOpenDoor() {
    assertEquals(DutchDoorState.OPEN, DutchDoorState.of(true, false));
    assertEquals(DutchDoorState.OPEN, DutchDoorState.of(true, true));
    assertEquals(DutchDoorState.UPPER_OPEN, DutchDoorState.of(false, true));
    assertEquals(DutchDoorState.CLOSED, DutchDoorState.of(false, false));
  }

  @Test
  @DisplayName("open at the top opens only the upper rows")
  void openAtTheTopOpensOnlyTheUpperRows() {
    assertFalse(DutchDoorState.UPPER_OPEN.opensRow(0, 4));
    assertFalse(DutchDoorState.UPPER_OPEN.opensRow(1, 4));
    assertTrue(DutchDoorState.UPPER_OPEN.opensRow(2, 4));
    assertTrue(DutchDoorState.UPPER_OPEN.opensRow(3, 4));
  }

  @Test
  @DisplayName("closed opens no row and open opens every row")
  void closedAndOpenTreatEveryRowAlike() {
    for (int row = 0; row < 5; row++) {
      assertFalse(DutchDoorState.CLOSED.opensRow(row, 5));
      assertTrue(DutchDoorState.OPEN.opensRow(row, 5));
    }
  }

  @Test
  @DisplayName("the states order from closed to open, which decides the sound and the lock check")
  void theStatesOrderFromClosedToOpen() {
    assertTrue(DutchDoorState.UPPER_OPEN.isMoreOpenThan(DutchDoorState.CLOSED));
    assertTrue(DutchDoorState.OPEN.isMoreOpenThan(DutchDoorState.UPPER_OPEN));
    assertFalse(DutchDoorState.CLOSED.isMoreOpenThan(DutchDoorState.UPPER_OPEN));
  }
}
