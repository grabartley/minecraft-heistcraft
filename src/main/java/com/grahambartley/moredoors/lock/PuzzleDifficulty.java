package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;

public record PuzzleDifficulty(int sweetSpread, int reach, int ticksToSlip, int wearPerSlip) {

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
    if (wearPerSlip < 1) {
      throw new IllegalArgumentException("A slip always costs the pick: " + wearPerSlip);
    }
  }

  public static PuzzleDifficulty of(final PickTier tier) {
    return switch (tier) {
      case GOLD -> new PuzzleDifficulty(10, 40, 30, PickWear.strainOn(tier));
      case COPPER -> new PuzzleDifficulty(6, 28, 22, PickWear.strainOn(tier));
      case IRON -> new PuzzleDifficulty(3, 7, 19, PickWear.strainOn(tier));
      case DIAMOND -> new PuzzleDifficulty(2, 6, 18, PickWear.strainOn(tier));
    };
  }

  public static PuzzleDifficulty of(final PickTier lock, final PickTier rating) {
    return PickFit.of(lock, rating).applyTo(of(lock));
  }

  public int sweetWidth() {
    return sweetSpread * 2 + 1;
  }
}
