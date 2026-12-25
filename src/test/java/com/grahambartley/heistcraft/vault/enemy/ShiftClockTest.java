package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ShiftClockTest {

  private static final long NOW = 100_000L;

  private static final long NOON = 6_000L;

  private final ShiftClock clock = new ShiftClock();

  @ParameterizedTest(name = "time of day {0}: {1}")
  @CsvSource({
    "19, true",
    "20, false",
    "12999, false",
    "13000, true",
    "13019, true",
    "13020, false",
    "23999, false",
    "24000, true",
    "61000, true",
    "61020, false"
  })
  @DisplayName("shifts change at dawn and at dusk, on any day")
  void beginsAtDawnAndDusk(final long timeOfDay, final boolean begins) {
    clock.tick(NOW - 1L, NOON);
    clock.tick(NOW, timeOfDay);
    assertEquals(
        begins ? Optional.of(new ShiftBreak(NOW)) : Optional.empty(), clock.beginning(NOW));
  }

  @ParameterizedTest(name = "{0} ticks after dusk: {1}")
  @CsvSource({"0, true", "1, true", "19, true", "20, false", "240, false", "599, false"})
  @DisplayName("a structure can only join a shift change in its first second")
  void nobodyJoinsLate(final long later, final boolean joins) {
    clock.tick(NOW - 1L, 12_999L);
    for (long passed = 0L; passed <= later; passed++) {
      clock.tick(NOW + passed, 13_000L + passed);
    }
    assertEquals(
        joins ? Optional.of(new ShiftBreak(NOW)) : Optional.empty(), clock.beginning(NOW + later));
  }

  @ParameterizedTest(name = "loaded at {0}")
  @ValueSource(longs = {0L, 13_000L, 13_010L, 24_000L})
  @DisplayName("a world loaded at dawn or dusk does not repeat the shift change")
  void loadedAtDusk(final long timeOfDay) {
    clock.tick(NOW, timeOfDay);
    clock.tick(NOW + 1L, timeOfDay);
    assertTrue(clock.beginning(NOW + 1L).isEmpty());
  }

  @Test
  @DisplayName("a day that stands still at dusk has one shift change, not one after another")
  void frozenDay() {
    clock.tick(NOW - 1L, 12_999L);
    clock.tick(NOW, 13_000L);
    assertTrue(clock.beginning(NOW).isPresent());
    clock.tick(NOW + 600L, 13_000L);
    assertTrue(clock.beginning(NOW + 600L).isEmpty());
  }

  @Test
  @DisplayName("sleeping from dusk to dawn starts the dawn change at once")
  void sleepingThrough() {
    clock.tick(NOW - 1L, 12_999L);
    clock.tick(NOW, 13_000L);
    clock.tick(NOW + 100L, 24_000L);
    assertEquals(Optional.of(new ShiftBreak(NOW + 100L)), clock.beginning(NOW + 100L));
  }

  @ParameterizedTest(name = "from {0} the next is at {1}")
  @CsvSource({
    "0, 13000",
    "12999, 13000",
    "13000, 24000",
    "23999, 24000",
    "24000, 37000",
    "60000, 61000",
    "61000, 72000"
  })
  @DisplayName("the next shift change is the next dawn or dusk")
  void next(final long timeOfDay, final long expected) {
    assertEquals(expected, ShiftClock.next(timeOfDay));
  }
}
