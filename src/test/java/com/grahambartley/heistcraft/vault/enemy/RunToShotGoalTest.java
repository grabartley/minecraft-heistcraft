package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RunToShotGoalTest {

  @Test
  @DisplayName("a guard runs to a gunshot at 1.3 times his walk")
  void runsToGunfire() {
    assertEquals(1.3, RunToShotGoal.SPEED / WalkToNoiseGoal.SPEED, 1.0e-9);
  }
}
