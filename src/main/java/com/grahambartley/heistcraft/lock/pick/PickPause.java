package com.grahambartley.heistcraft.lock.pick;

public record PickPause(PickFinish reason, int ticks) {

  public static final PickPause NONE = new PickPause(PickFinish.NONE, 0);

  public PickPause {
    if (ticks <= 0) {
      reason = PickFinish.NONE;
      ticks = 0;
    }
  }

  public boolean isRunning() {
    return ticks > 0;
  }

  public PickPause ticked() {
    return new PickPause(reason, ticks - 1);
  }
}
