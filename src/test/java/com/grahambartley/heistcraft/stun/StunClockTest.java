package com.grahambartley.heistcraft.stun;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StunClockTest {

  @ParameterizedTest
  @CsvSource({
    "100, 80, 0, 180",
    "100, 80, 150, 180",
    "100, 80, 500, 500",
    "100, 0, 0, 100",
    "100, -20, 0, 100"
  })
  @DisplayName("a new stun runs from now and never cuts a longer one short")
  void untilKeepsTheLongerStun(
      final long now, final int ticks, final long current, final long expected) {
    assertEquals(expected, StunClock.until(now, ticks, current));
  }

  @Test
  @DisplayName("a stun holds up to the tick before it ends")
  void activeUntilTheEnd() {
    assertTrue(StunClock.active(179, 180));
    assertFalse(StunClock.active(180, 180));
    assertFalse(StunClock.active(181, 180));
  }
}
