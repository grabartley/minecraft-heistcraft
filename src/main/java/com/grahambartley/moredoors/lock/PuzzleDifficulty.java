package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;

public record PuzzleDifficulty(int sweetSpread, int reach, int ticksToSlip) {

  public static final int ANGLE_TOP = 180;
  public static final int WIDEST_SPREAD = 45;
  public static final int WIDEST_REACH = 90;

  public PuzzleDifficulty {
    if (sweetSpread < 0 || sweetSpread > WIDEST_SPREAD) {
      throw new IllegalArgumentException("A sweet spot must fit the lock: " + sweetSpread);
    }
    if (reach < 1 || reach > WIDEST_REACH) {
      throw new IllegalArgumentException("A lock answers a near miss within its reach: " + reach);
    }
    if (ticksToSlip < 1) {
      throw new IllegalArgumentException("A stuck lock takes time to slip: " + ticksToSlip);
    }
  }

  public static PuzzleDifficulty of(final PickTier tier) {
    return switch (tier) {
      case GOLD -> new PuzzleDifficulty(14, 40, 30);
      case COPPER -> new PuzzleDifficulty(9, 30, 24);
      case IRON -> new PuzzleDifficulty(3, 18, 16);
      case DIAMOND -> new PuzzleDifficulty(1, 11, 10);
    };
  }

  public int sweetWidth() {
    return sweetSpread * 2 + 1;
  }
}
