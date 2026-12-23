package com.grahambartley.heistcraft.lock.pick;

public enum PickFinish {
  NONE,
  UNLOCKED,
  SNAPPED,
  RELOADING,
  HALF_DONE;

  public boolean brokeThePick() {
    return this == SNAPPED || this == RELOADING;
  }

  public boolean closesTheScreen() {
    return this == UNLOCKED || this == SNAPPED;
  }
}
