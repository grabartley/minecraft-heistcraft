package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.lock.LockMetal;

public final class DrillRules {

  public static final int GUARD_RADIUS = 8;
  public static final int MUSCLE_GUARD_RADIUS = 12;
  public static final int SOUND_EVERY_SECONDS = 2;

  private DrillRules() {}

  public static Verdict verdict(final boolean enabled, final LockMetal metal) {
    if (!enabled) {
      return Verdict.TURNED_OFF;
    }
    return metal == LockMetal.NETHERITE ? Verdict.NETHERITE : Verdict.MOUNT;
  }

  public static boolean guards(final double squaredDistance, final boolean muscle) {
    final int radius = muscle ? MUSCLE_GUARD_RADIUS : GUARD_RADIUS;
    return squaredDistance <= (double) radius * radius;
  }

  public static boolean isThrough(final int seconds, final int drillSeconds) {
    return seconds >= drillSeconds;
  }

  public static boolean makesNoise(final int seconds) {
    return seconds % SOUND_EVERY_SECONDS == 1;
  }

  public enum Verdict {
    MOUNT,
    TURNED_OFF,
    NETHERITE
  }
}
