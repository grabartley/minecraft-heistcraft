package com.grahambartley.heistcraft.block;

import net.minecraft.util.math.Direction;

public final class DoorModelTurn {

  private static final float FROM_EAST = 90.0f;
  private static final float WHOLE_TURN = 360.0f;

  private DoorModelTurn() {}

  public static float degrees(final Direction facing) {
    return (facing.asRotation() + FROM_EAST) % WHOLE_TURN;
  }

  public static float alongWidth(final Direction width) {
    return degrees(width.rotateYCounterclockwise());
  }
}
