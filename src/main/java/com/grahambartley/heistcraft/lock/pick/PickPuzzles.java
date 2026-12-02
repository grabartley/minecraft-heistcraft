package com.grahambartley.heistcraft.lock.pick;

import net.minecraft.util.math.random.Random;

public final class PickPuzzles {

  public static final int EDGE_MARGIN = 7;

  private PickPuzzles() {}

  public static PickPuzzle generate(final PuzzleDifficulty difficulty, final Random random) {
    final int lowest = lowestSweetSpot(difficulty);
    final int spread = PickControl.ANGLE_TOP - lowest * 2 + 1;
    return new PickPuzzle(lowest + random.nextInt(spread), difficulty);
  }

  public static int lowestSweetSpot(final PuzzleDifficulty difficulty) {
    return difficulty.sweetSpread() + EDGE_MARGIN;
  }
}
