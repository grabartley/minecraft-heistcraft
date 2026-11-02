package com.grahambartley.moredoors.lock.pick;

public enum PickFinish {
  NONE,
  UNLOCKED,
  SNAPPED,
  RELOADING;

  public boolean closesTheScreen() {
    return this == UNLOCKED || this == SNAPPED;
  }
}
