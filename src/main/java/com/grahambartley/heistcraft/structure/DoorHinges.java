package com.grahambartley.heistcraft.structure;

import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;

public final class DoorHinges {

  private DoorHinges() {}

  public static boolean leftHingeIsAtFirstColumn(final Direction facing) {
    return facing == Direction.EAST || facing == Direction.NORTH;
  }

  public static DoorHinge hingedAtFirstColumn(final Direction facing) {
    return leftHingeIsAtFirstColumn(facing) ? DoorHinge.LEFT : DoorHinge.RIGHT;
  }

  public static DoorHinge hingedAtLastColumn(final Direction facing) {
    return leftHingeIsAtFirstColumn(facing) ? DoorHinge.RIGHT : DoorHinge.LEFT;
  }
}
