package com.grahambartley.moredoors.lock.pick;

public final class PickWear {

  public static final int LETTING_GO = 4;

  private PickWear() {}

  public static int strainLimit(final PuzzleDifficulty difficulty, final PickCondition condition) {
    return Math.max(Math.round(difficulty.ticksToSnap() * condition.fraction()), 1);
  }

  public static int leftOver(final int strain, final int limit, final PickCondition condition) {
    return Math.ceilDiv(Math.min(strain, limit) * condition.left(), limit);
  }
}
