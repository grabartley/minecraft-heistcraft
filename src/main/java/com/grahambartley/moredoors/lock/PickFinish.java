package com.grahambartley.moredoors.lock;

public enum PickFinish {
  NONE,
  UNLOCKED,
  SNAPPED,
  RELOADING;

  public boolean closesTheScreen() {
    return this == UNLOCKED || this == SNAPPED;
  }
}
