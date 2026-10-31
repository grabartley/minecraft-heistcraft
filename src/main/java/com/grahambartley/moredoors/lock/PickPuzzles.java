package com.grahambartley.moredoors.lock;

import net.minecraft.util.math.random.Random;

public final class PickPuzzles {

  public static final int SWEET_LOWEST = 8;
  public static final int SWEET_HIGHEST = 172;

  private PickPuzzles() {}

  public static PickPuzzle generate(final PuzzleDifficulty difficulty, final Random random) {
    return new PickPuzzle(
        SWEET_LOWEST + random.nextInt(SWEET_HIGHEST - SWEET_LOWEST + 1), difficulty);
  }
}
