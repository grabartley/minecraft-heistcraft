package com.grahambartley.moredoors.lock;

public record PickControl(int pin, int tension, int lift) {

  public static final PickControl RESTING = new PickControl(0, 0, 0);

  public PickControl {
    pin = Math.clamp((long) pin, 0, PuzzleDifficulty.MOST_PINS - 1);
    tension = Math.clamp((long) tension, 0, PuzzleDifficulty.MOST_TENSION);
    lift = Math.clamp((long) lift, 0, PuzzleDifficulty.LIFT_TOP);
  }

  public boolean isSlack() {
    return tension == 0;
  }

  public boolean isLifting() {
    return lift > 0;
  }
}
