package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;

public final class PickWear {

  public static final int LETTING_GO = 4;

  private PickWear() {}

  public static int leftOver(final int strain, final PuzzleDifficulty difficulty) {
    return Math.ceilDiv(strain * difficulty.wearPerSlip(), difficulty.ticksToSlip());
  }

  public static int strainOn(final PickTier tier) {
    return switch (tier) {
      case GOLD, COPPER -> 1;
      case IRON, DIAMOND -> 3;
    };
  }
}
