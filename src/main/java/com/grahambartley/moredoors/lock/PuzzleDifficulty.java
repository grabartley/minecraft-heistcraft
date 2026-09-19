package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;

public record PuzzleDifficulty(int pins, int tolerance) {

  public static final int TRACK_LENGTH = 100;
  public static final int FEWEST_PINS = 1;
  public static final int MOST_PINS = 8;
  public static final int TIGHTEST_TOLERANCE = 1;

  public PuzzleDifficulty {
    if (pins < FEWEST_PINS || pins > MOST_PINS) {
      throw new IllegalArgumentException("A lock has between one and eight pins: " + pins);
    }
    if (tolerance < TIGHTEST_TOLERANCE || tolerance * 2 >= TRACK_LENGTH) {
      throw new IllegalArgumentException(
          "A pin's tolerance must fit inside the lock: " + tolerance);
    }
  }

  public static PuzzleDifficulty of(final PickTier tier) {
    return switch (tier) {
      case GOLD -> new PuzzleDifficulty(3, 14);
      case COPPER -> new PuzzleDifficulty(4, 11);
      case IRON -> new PuzzleDifficulty(5, 8);
      case DIAMOND -> new PuzzleDifficulty(5, 5);
    };
  }
}
