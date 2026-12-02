package com.grahambartley.heistcraft.lock.pick;

public record PickControl(int angle, boolean turning) {

  public static final int ANGLE_TOP = 180;
  public static final PickControl RESTING = new PickControl(ANGLE_TOP / 2, false);

  public PickControl {
    angle = clampAngle(angle);
  }

  public static int clampAngle(final int angle) {
    return (int) Math.clamp((long) angle, 0, ANGLE_TOP);
  }
}
