package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.lock.PickAttempts;
import com.grahambartley.moredoors.lock.PuzzleAttempts;

public final class MinigameTestSupport {

  private MinigameTestSupport() {}

  public static void picking(final boolean minigameEnabled, final float breakChance) {
    PickAttempts.shared().clear();
    PuzzleAttempts.shared().clear();
    LockTestSupport.applyLockConfig(
        locks ->
            locks.withPicking(
                locks
                    .picking()
                    .withDurations(LockTestSupport.FAST_PICKS)
                    .withBreakChance(breakChance)
                    .withMinigameEnabled(minigameEnabled)));
  }

  public static void restore() {
    PickAttempts.shared().clear();
    PuzzleAttempts.shared().clear();
    LockTestSupport.applyLockConfig(locks -> locks.withPicking(PickingConfig.DEFAULT));
  }
}
