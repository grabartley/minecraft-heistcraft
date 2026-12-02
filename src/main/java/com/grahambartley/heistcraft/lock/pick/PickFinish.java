package com.grahambartley.heistcraft.lock.pick;

public enum PickFinish {
  NONE,
  UNLOCKED,
  SNAPPED,
  RELOADING;

  public boolean closesTheScreen() {
    return this == UNLOCKED || this == SNAPPED;
  }
}
