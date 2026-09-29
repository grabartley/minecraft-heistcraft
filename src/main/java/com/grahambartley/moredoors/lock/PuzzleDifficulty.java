package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.PickTier;

public record PuzzleDifficulty(int pins, int sweetSpot, int window) {

  public static final int FEWEST_PINS = 1;
  public static final int MOST_PINS = 8;
  public static final int MOST_TENSION = 7;
  public static final int LIFT_TOP = 20;
  public static final int SHEAR_LOWEST = 7;
  public static final int SHEAR_HIGHEST = 13;
  public static final int WIDEST_WINDOW = LIFT_TOP - SHEAR_HIGHEST;

  public PuzzleDifficulty {
    if (pins < FEWEST_PINS || pins > MOST_PINS) {
      throw new IllegalArgumentException("A lock has between one and eight pins: " + pins);
    }
    if (sweetSpot < 1 || sweetSpot > MOST_TENSION) {
      throw new IllegalArgumentException(
          "A pin binds under between one and every level of tension: " + sweetSpot);
    }
    if (window < 1 || window > WIDEST_WINDOW) {
      throw new IllegalArgumentException("A pin's set window must fit its travel: " + window);
    }
  }

  public static PuzzleDifficulty of(final PickTier tier) {
    return switch (tier) {
      case GOLD -> new PuzzleDifficulty(3, 3, 4);
      case COPPER -> new PuzzleDifficulty(4, 3, 3);
      case IRON -> new PuzzleDifficulty(5, 2, 2);
      case DIAMOND -> new PuzzleDifficulty(6, 2, 1);
    };
  }
}
