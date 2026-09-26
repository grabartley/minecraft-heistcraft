package com.grahambartley.moredoors.lock;

import java.util.List;

public record PickPuzzle(List<Integer> setPoints, int tolerance) {

  public PickPuzzle {
    if (setPoints == null || setPoints.isEmpty()) {
      throw new IllegalArgumentException("A lock with no pins cannot be picked");
    }
    if (tolerance < PuzzleDifficulty.TIGHTEST_TOLERANCE) {
      throw new IllegalArgumentException("A pin needs a tolerance to be found in: " + tolerance);
    }
    for (final Integer point : setPoints) {
      if (point == null || point < 0 || point > PuzzleDifficulty.TRACK_LENGTH) {
        throw new IllegalArgumentException("A pin sits somewhere on the track: " + point);
      }
    }
    setPoints = List.copyOf(setPoints);
  }

  public int pins() {
    return setPoints.size();
  }

  public PinFeel feelAt(final int pin, final int position) {
    if (pin < 0 || pin >= pins() || position < 0 || position > PuzzleDifficulty.TRACK_LENGTH) {
      return PinFeel.COLD;
    }
    return PinFeel.at(Math.abs(position - setPoints.get(pin)), tolerance);
  }

  public boolean accepts(final int pin, final int position) {
    if (pin < 0 || pin >= pins() || position < 0 || position > PuzzleDifficulty.TRACK_LENGTH) {
      return false;
    }
    return Math.abs(position - setPoints.get(pin)) <= tolerance;
  }
}
