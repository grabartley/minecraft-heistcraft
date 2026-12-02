package com.grahambartley.heistcraft.frame;

import net.minecraft.util.math.Direction;

public final class DoorOrientation {

  private DoorOrientation() {}

  public static Direction widthDirection(final Direction facing) {
    return switch (facing.getAxis()) {
      case X -> Direction.SOUTH;
      case Z -> Direction.EAST;
      case Y ->
          throw new IllegalArgumentException("A door cannot face " + facing + ", it is not level");
    };
  }
}
