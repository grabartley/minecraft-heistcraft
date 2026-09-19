package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickingConfigTest {

  @Test
  @DisplayName("picking ships with the shipped durations, a quarter break chance, and the minigame")
  void documentedDefaults() {
    assertEquals(PickDurations.DEFAULT, PickingConfig.DEFAULT.durations());
    assertEquals(PickingConfig.DEFAULT_BREAK_CHANCE, PickingConfig.DEFAULT.breakChance());
    assertTrue(PickingConfig.DEFAULT.minigameEnabled());
  }

  @ParameterizedTest
  @CsvSource({"0.0,0.0", "0.25,0.25", "1.0,1.0"})
  @DisplayName("a break chance inside the allowed range is kept as it was given")
  void keepsAnAllowedBreakChance(final float requested, final float expected) {
    assertEquals(expected, PickingConfig.DEFAULT.withBreakChance(requested).breakChance());
  }

  @ParameterizedTest
  @CsvSource({"-0.5,0.0", "1.5,1.0", "-100.0,0.0", "100.0,1.0"})
  @DisplayName("a break chance outside the allowed range is pulled back into it")
  void clampsAnImpossibleBreakChance(final float requested, final float expected) {
    assertEquals(expected, PickingConfig.DEFAULT.withBreakChance(requested).breakChance());
  }

  @Test
  @DisplayName("durations where a harder metal picks faster are reconciled rather than kept")
  void clampsIncoherentDurations() {
    final PickDurations requested = new PickDurations(160, 100, 60, 40);

    assertEquals(requested.clamped(), PickingConfig.DEFAULT.withDurations(requested).durations());
  }

  @Test
  @DisplayName("missing durations fall back to the shipped ones rather than to nothing")
  void fallsBackToTheShippedDurations() {
    assertEquals(PickDurations.DEFAULT, PickingConfig.DEFAULT.withDurations(null).durations());
  }

  @Test
  @DisplayName("turning the minigame off leaves the timer settings alone")
  void turningTheMinigameOffTouchesNothingElse() {
    final PickingConfig timed = PickingConfig.DEFAULT.withMinigameEnabled(false);

    assertFalse(timed.minigameEnabled());
    assertEquals(PickingConfig.DEFAULT.durations(), timed.durations());
    assertEquals(PickingConfig.DEFAULT.breakChance(), timed.breakChance());
  }
}
