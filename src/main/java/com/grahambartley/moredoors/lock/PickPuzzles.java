package com.grahambartley.moredoors.lock;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.random.Random;

public final class PickPuzzles {

  private PickPuzzles() {}

  public static PickPuzzle generate(final PuzzleDifficulty difficulty, final Random random) {
    final int lowest = difficulty.tolerance();
    final int highest = PuzzleDifficulty.TRACK_LENGTH - difficulty.tolerance();
    final List<Integer> setPoints = new ArrayList<>(difficulty.pins());
    for (int pin = 0; pin < difficulty.pins(); pin++) {
      setPoints.add(lowest + random.nextInt(highest - lowest + 1));
    }
    return new PickPuzzle(setPoints, difficulty.tolerance());
  }
}
