package com.grahambartley.heistcraft.vault.enemy;

import java.util.Optional;

public final class IdleSchedule {

  public static final int PERIOD_TICKS = 240;
  public static final int GESTURE_TICKS = 44;
  private static final int STAGGER_TICKS = 37;

  private IdleSchedule() {}

  public static Optional<EnemyClip> gesture(final int age, final int seed) {
    final int shifted = age + Math.floorMod(seed * STAGGER_TICKS, PERIOD_TICKS);
    if (Math.floorMod(shifted, PERIOD_TICKS) >= GESTURE_TICKS) {
      return Optional.empty();
    }
    final int slot = Math.floorDiv(shifted, PERIOD_TICKS);
    return Optional.of(
        Math.floorMod(slot + seed, 2) == 0 ? EnemyClip.IDLE_ONE : EnemyClip.IDLE_TWO);
  }
}
