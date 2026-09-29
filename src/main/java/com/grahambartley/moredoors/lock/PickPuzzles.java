package com.grahambartley.moredoors.lock;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.util.math.random.Random;

public final class PickPuzzles {

  private PickPuzzles() {}

  public static PickPuzzle generate(final PuzzleDifficulty difficulty, final Random random) {
    final List<LockPin> pins = new ArrayList<>(difficulty.pins());
    final List<Integer> order = new ArrayList<>(difficulty.pins());
    final int shearSpread = PuzzleDifficulty.SHEAR_HIGHEST - PuzzleDifficulty.SHEAR_LOWEST + 1;
    final int lightestSpread = PuzzleDifficulty.MOST_TENSION - difficulty.sweetSpot() + 1;
    for (int pin = 0; pin < difficulty.pins(); pin++) {
      final int lightest = 1 + random.nextInt(lightestSpread);
      pins.add(
          new LockPin(
              PuzzleDifficulty.SHEAR_LOWEST + random.nextInt(shearSpread),
              lightest,
              lightest + difficulty.sweetSpot() - 1));
      order.add(pin);
    }
    Util.shuffle(order, random);
    return new PickPuzzle(pins, order, difficulty.window());
  }
}
