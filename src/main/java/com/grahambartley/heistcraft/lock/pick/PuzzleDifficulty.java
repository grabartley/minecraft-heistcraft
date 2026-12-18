package com.grahambartley.heistcraft.lock.pick;

import com.grahambartley.heistcraft.config.PickTier;

public record PuzzleDifficulty(int sweetSpread, int reach, int ticksToSnap) {

  public static final int WIDEST_SPREAD = 45;
  public static final double LOCKSMITH_SWEET_WIDTH = 1.2;
  public static final double LOCKSMITH_SNAP_RATE = 0.75;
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
    final double width = sweetWidth() * LOCKSMITH_SWEET_WIDTH;
    return new PuzzleDifficulty(
        Math.min((int) Math.round((width - 1) / 2), WIDEST_SPREAD),
        reach,
        (int) Math.round(ticksToSnap / LOCKSMITH_SNAP_RATE));
  }

  public int sweetWidth() {
    return sweetSpread * 2 + 1;
  }
}
