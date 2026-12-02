package com.grahambartley.heistcraft.knock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TickCooldownsTest {

  @Test
  @DisplayName("something never started is ready at once")
  void unstartedIsReady() {
    final TickCooldowns<String> cooldowns = new TickCooldowns<>();

    assertEquals(0, cooldowns.remaining("bell", 100, 40));
    assertTrue(cooldowns.tryStart("bell", 100, 40));
  }

  @ParameterizedTest
  @CsvSource({"100,40", "101,39", "139,1", "140,0", "500,0"})
  @DisplayName("the time left counts down from the start and stops at zero")
  void remainingCountsDown(final long now, final long left) {
    final TickCooldowns<String> cooldowns = new TickCooldowns<>();
    cooldowns.start("bell", 100, 40);

    assertEquals(left, cooldowns.remaining("bell", now, 40));
  }

  @Test
  @DisplayName("a second start inside the cooldown is refused and does not restart the clock")
  void aSecondStartInsideTheCooldownIsRefused() {
    final TickCooldowns<String> cooldowns = new TickCooldowns<>();
    cooldowns.tryStart("knocker", 10, 4);

    assertFalse(cooldowns.tryStart("knocker", 12, 4));
    assertTrue(cooldowns.tryStart("knocker", 14, 4));
  }

  @Test
  @DisplayName("each key keeps its own clock")
  void keysAreIndependent() {
    final TickCooldowns<String> cooldowns = new TickCooldowns<>();
    cooldowns.start("front", 10, 40);

    assertTrue(cooldowns.tryStart("back", 11, 40));
    assertFalse(cooldowns.tryStart("front", 11, 40));
  }

  @Test
  @DisplayName("a clock that runs backwards, as in a freshly loaded world, never locks a key out")
  void aClockRunningBackwardsFreesTheKey() {
    final TickCooldowns<String> cooldowns = new TickCooldowns<>();
    cooldowns.start("bell", 10_000, 40);

    assertEquals(0, cooldowns.remaining("bell", 5, 40));
  }

  @Test
  @DisplayName("starting a clock forgets every clock that has run out, so nothing piles up")
  void startingForgetsFinishedClocks() {
    final TickCooldowns<String> cooldowns = new TickCooldowns<>();
    cooldowns.start("left the server", 10, 4);
    cooldowns.start("broken doorbell", 11, 4);

    cooldowns.start("still here", 20, 4);

    assertEquals(1, cooldowns.running());
  }

  @Test
  @DisplayName("a clock still running survives someone else starting theirs")
  void runningClocksAreKept() {
    final TickCooldowns<String> cooldowns = new TickCooldowns<>();
    cooldowns.start("front", 10, 40);

    cooldowns.start("back", 20, 40);

    assertEquals(2, cooldowns.running());
  }
}
