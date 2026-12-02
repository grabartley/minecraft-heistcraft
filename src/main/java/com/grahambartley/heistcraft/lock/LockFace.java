package com.grahambartley.heistcraft.lock;

import net.minecraft.util.math.Direction;

public enum LockFace {
  FRONT,
  BACK;

  public Direction litFrom(final Direction facing) {
    return this == FRONT ? facing : facing.getOpposite();
  }

  public float turnDegrees() {
    return this == FRONT ? 0.0f : 180.0f;
  }
}
