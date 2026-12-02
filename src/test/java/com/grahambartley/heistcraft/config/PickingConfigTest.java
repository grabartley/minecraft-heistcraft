package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickingConfigTest {

  @Test
  @DisplayName("picking ships with the shipped durations and the minigame switched on")
  void documentedDefaults() {
    assertEquals(PickDurations.DEFAULT, PickingConfig.DEFAULT.durations());
    assertTrue(PickingConfig.DEFAULT.minigameEnabled());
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
  }
}
