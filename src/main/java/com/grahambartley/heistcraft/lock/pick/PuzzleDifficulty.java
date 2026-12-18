package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.PickTier;

public record PuzzleDifficulty(int sweetSpread, int reach, int ticksToSnap) {

  public static final int WIDEST_SPREAD = 45;
  public static final int WIDEST_REACH = 90;

  public PuzzleDifficulty {
    if (sweetSpread < 0 || sweetSpread > WIDEST_SPREAD) {
      throw new IllegalArgumentException("A sweet spot must fit the lock: " + sweetSpread);
    }
    if (reach < 1 || reach > WIDEST_REACH) {
      throw new IllegalArgumentException("A lock answers a near miss within its reach: " + reach);
    }
    if (ticksToSnap < 1) {
      throw new IllegalArgumentException("A stuck lock takes time to snap: " + ticksToSnap);
    }
  }

  public static PuzzleDifficulty of(final PickTier tier) {
    return switch (tier) {
      case GOLD -> new PuzzleDifficulty(10, 40, 24);
      case COPPER -> new PuzzleDifficulty(6, 28, 18);
      case IRON -> new PuzzleDifficulty(3, 7, 15);
      case DIAMOND -> new PuzzleDifficulty(2, 6, 14);
    };
  }

  public static PuzzleDifficulty of(final PickTier lock, final PickTier rating) {
    return PickFit.of(lock, rating).applyTo(of(lock));
  }

  public PuzzleDifficulty withLocksmithPerk() {
    return new PuzzleDifficulty(
        Math.min(sweetWidth() * 3 / 5, WIDEST_SPREAD), reach, (ticksToSnap * 4 + 1) / 3);
  }

  public int sweetWidth() {
    return sweetSpread * 2 + 1;
  }
}
