package com.grahambartley.moredoors.lock;

public enum LockFace {
  FRONT,
  BACK;

  public double proudSign() {
    return this == FRONT ? 1.0 : -1.0;
  }

  public float turnDegrees() {
    return this == FRONT ? 0.0f : 180.0f;
  }
}
