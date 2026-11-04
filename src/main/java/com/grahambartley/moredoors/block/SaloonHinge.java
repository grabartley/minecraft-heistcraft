package com.grahambartley.moredoors.block;

import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class SaloonHinge {

  private static final Vec3d CENTRE = new Vec3d(0.5, 0.0, 0.5);
  private static final float MODEL_TURN_FROM_EAST = 90.0f;
  private static final float WHOLE_TURN = 360.0f;

  private SaloonHinge() {}

  public static Vec3d pivot(final Direction facing, final DoorHinge hinge) {
    final Vec3d inModel = new Vec3d(0.5, 0.0, hinge == DoorHinge.LEFT ? 0.0 : 1.0);
    final float modelTurn = (facing.asRotation() + MODEL_TURN_FROM_EAST) % WHOLE_TURN;
    return inModel.subtract(CENTRE).rotateY((float) Math.toRadians(-modelTurn)).add(CENTRE);
  }

  public static int forwardSign(final DoorHinge hinge) {
    return hinge == DoorHinge.LEFT ? 1 : -1;
  }
}
