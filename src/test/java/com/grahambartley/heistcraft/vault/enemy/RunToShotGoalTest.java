package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RunToShotGoalTest {

  @Test
  @DisplayName("a guard covers 1.3 times the ground, which goes with the square of his speed")
  void runsToGunfire() {
    assertEquals(
        1.3, groundCoveredAt(RunToShotGoal.SPEED) / groundCoveredAt(WalkToNoiseGoal.SPEED), 1.0e-6);
  }

  private static double groundCoveredAt(final double navigationSpeed) {
    return navigationSpeed * navigationSpeed;
  }
}
