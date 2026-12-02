package com.grahambartley.heistcraft.block;

import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class SaloonHinge {

  private static final Vec3d CENTRE = new Vec3d(0.5, 0.0, 0.5);

  private SaloonHinge() {}

  public static Vec3d pivot(final Direction facing, final DoorHinge hinge) {
    final Vec3d inModel = new Vec3d(0.5, 0.0, hinge == DoorHinge.LEFT ? 0.0 : 1.0);
    final float modelTurn = DoorModelTurn.degrees(facing);
    return inModel.subtract(CENTRE).rotateY((float) Math.toRadians(-modelTurn)).add(CENTRE);
  }

  public static int forwardSign(final DoorHinge hinge) {
    return hinge == DoorHinge.LEFT ? 1 : -1;
  }
}
