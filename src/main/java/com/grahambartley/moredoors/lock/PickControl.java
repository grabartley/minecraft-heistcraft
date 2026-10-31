package com.grahambartley.moredoors.lock;

public record PickControl(int angle, boolean turning) {

  public static final PickControl RESTING = new PickControl(PuzzleDifficulty.ANGLE_TOP / 2, false);

  public PickControl {
    angle = Math.clamp((long) angle, 0, PuzzleDifficulty.ANGLE_TOP);
  }
}
