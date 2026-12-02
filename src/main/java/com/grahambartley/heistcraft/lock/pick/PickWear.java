package com.grahambartley.heistcraft.lock.pick;

public final class PickWear {

  public static final int LETTING_GO = 4;

  private PickWear() {}

  public static int strainLimit(final PuzzleDifficulty difficulty, final PickCondition condition) {
    return Math.max(Math.round(difficulty.ticksToSnap() * condition.fraction()), 1);
  }

  public static float shownStrain(
      final int strain, final PuzzleDifficulty difficulty, final PickCondition condition) {
    final int limit = strainLimit(difficulty, condition);
    final int full = Math.max(difficulty.ticksToSnap(), limit);
    final int spent = full - limit;
    return Math.clamp((float) (spent + Math.min(strain, limit)) / full, 0.0f, 1.0f);
  }

  public static int leftOver(final int strain, final int limit, final PickCondition condition) {
    return Math.ceilDiv(Math.min(strain, limit) * condition.left(), limit);
  }
}
