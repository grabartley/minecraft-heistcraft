package com.grahambartley.heistcraft.pet;

import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.grahambartley.heistcraft.leaf.FlapColumn;
import net.minecraft.util.math.Direction;

public final class PetFlapColumn {

  private PetFlapColumn() {}

  public static int of(final int width, final Direction facing) {
    return FlapColumn.of(width, columnsRunRightward(facing));
  }

  public static boolean columnsRunRightward(final Direction facing) {
    return DoorOrientation.widthDirection(facing) == facing.rotateYClockwise();
  }
}
