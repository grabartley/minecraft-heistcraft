package com.grahambartley.heistcraft.camouflage;

import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;

public final class LeafSide {

  private LeafSide() {}

  public static Direction ofHinge(final Direction facing, final DoorHinge hinge) {
    return hinge == DoorHinge.RIGHT ? facing.rotateYClockwise() : facing.rotateYCounterclockwise();
  }
}
