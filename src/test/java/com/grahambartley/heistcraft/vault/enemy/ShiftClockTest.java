package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShiftClockTest {

  private static final long NOW = 100_000L;

  private final ShiftClock clock = new ShiftClock();

  @ParameterizedTest(name = "time of day {0}: {1}")
  @CsvSource({
    "0, true",
    "599, true",
    "600, false",
    "6000, false",
    "12999, false",
    "13000, true",
    "13599, true",
    "13600, false",
    "23999, false",
    "24000, true",
    "61000, true",
    "61600, false"
  })
  @DisplayName("shifts change for 30 seconds from dawn and from dusk, on any day")
  void runsAtDawnAndDusk(final long timeOfDay, final boolean running) {
    clock.tick(NOW, timeOfDay);
    assertEquals(running, clock.running(NOW).isPresent());
  }

  @ParameterizedTest(name = "time of day {0} is {1} ticks in")
  @CsvSource({"0, 0", "250, 250", "13000, 0", "13599, 599"})
  @DisplayName("a world loaded part way through a shift change picks it up where it was")
  void startsWhenTheDayDid(final long timeOfDay, final long elapsed) {
    clock.tick(NOW, timeOfDay);
    assertEquals(Optional.of(new ShiftBreak(NOW - elapsed)), clock.running(NOW));
  }

  @Test
  @DisplayName("a shift change keeps its start as the day goes on and ends after 30 seconds")
  void runsOnce() {
    for (long passed = 0L; passed < 600L; passed++) {
      clock.tick(NOW + passed, 13_000L + passed);
      assertEquals(Optional.of(new ShiftBreak(NOW)), clock.running(NOW + passed));
    }
    clock.tick(NOW + 600L, 13_600L);
    assertTrue(clock.running(NOW + 600L).isEmpty());
  }

  @Test
  @DisplayName("a day that stands still at dusk has one shift change, not one after another")
  void frozenDay() {
    clock.tick(NOW, 13_000L);
    clock.tick(NOW + 600L, 13_000L);
    clock.tick(NOW + 5000L, 13_000L);
    assertTrue(clock.running(NOW + 5000L).isEmpty());
  }

  @Test
  @DisplayName("sleeping from dusk to dawn starts the dawn change at once")
  void sleepingThrough() {
    clock.tick(NOW, 13_000L);
    clock.tick(NOW + 100L, 24_000L);
    assertEquals(Optional.of(new ShiftBreak(NOW + 100L)), clock.running(NOW + 100L));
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
