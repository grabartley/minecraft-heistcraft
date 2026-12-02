package com.grahambartley.heistcraft.lock.pick;

public record PickPuzzle(int sweetSpot, PuzzleDifficulty difficulty) {

  public static final int OPEN_TURN = 90;
  public static final int NEAREST_MISS_TURN = 77;
  public static final int STUCK_TURN = 6;

  public PickPuzzle {
    if (sweetSpot < 0 || sweetSpot > PickControl.ANGLE_TOP) {
      throw new IllegalArgumentException("A sweet spot sits inside the pick's sweep: " + sweetSpot);
    }
    if (difficulty == null) {
      throw new IllegalArgumentException("A lock needs a difficulty");
    }
  }

  public int turnLimit(final int angle) {
    final int off = Math.abs(angle - sweetSpot) - difficulty.sweetSpread();
    if (off <= 0) {
      return OPEN_TURN;
    }
    if (off >= difficulty.reach()) {
      return STUCK_TURN;
    }
    final float nearness = 1.0f - (float) off / difficulty.reach();
    return STUCK_TURN + Math.round((NEAREST_MISS_TURN - STUCK_TURN) * nearness);
  }
}
