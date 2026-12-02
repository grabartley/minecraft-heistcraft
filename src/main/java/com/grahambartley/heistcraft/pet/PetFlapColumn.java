package com.grahambartley.heistcraft.pet;

import com.grahambartley.heistcraft.frame.DoorOrientation;
import net.minecraft.util.math.Direction;

public final class PetFlapColumn {

  private PetFlapColumn() {}

  public static int of(final int width, final Direction facing) {
    if (width < 1) {
      throw new IllegalArgumentException("A door is at least one block wide");
    }
    if (width % 2 == 1) {
      return width / 2;
    }
    return columnsRunRightward(facing) ? width / 2 - 1 : width / 2;
  }

  public static boolean columnsRunRightward(final Direction facing) {
    return DoorOrientation.widthDirection(facing) == facing.rotateYClockwise();
  }
}
