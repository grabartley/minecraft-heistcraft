package com.grahambartley.heistcraft.lock;

import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class LockSwing {

  public static final float QUARTER_TURN = 90.0f;

  private LockSwing() {}

  public static float turnDegrees(
      final boolean open, final Direction facing, final DoorHinge hinge) {
    if (!open) {
      return 0.0f;
    }
    return LockPlacement.openingDirection(facing, hinge) == turnedTowards(facing)
        ? QUARTER_TURN
        : -QUARTER_TURN;
  }

  public static Vec3d swing(final Vec3d offset, final Direction facing, final DoorHinge hinge) {
    return swing(offset, facing, hinge, LockPlacement.LEAF_THICKNESS);
  }

  public static Vec3d swing(
      final Vec3d offset,
      final Direction facing,
      final DoorHinge hinge,
      final double leafThickness) {
    final Vec3d pivot = hingePost(facing, hinge, leafThickness);
    final double turn = Math.toRadians(turnDegrees(true, facing, hinge));
    final double alongX = offset.getX() - pivot.getX();
    final double alongZ = offset.getZ() - pivot.getZ();
    return new Vec3d(
        pivot.getX() + alongX * Math.cos(turn) + alongZ * Math.sin(turn),
        offset.getY(),
        pivot.getZ() - alongX * Math.sin(turn) + alongZ * Math.cos(turn));
  }

  static Vec3d hingePost(final Direction facing, final DoorHinge hinge) {
    return hingePost(facing, hinge, LockPlacement.LEAF_THICKNESS);
  }

  private static Vec3d hingePost(
      final Direction facing, final DoorHinge hinge, final double leafThickness) {
    final Direction opening = LockPlacement.openingDirection(facing, hinge);
    final double halfLeaf = leafThickness / 2.0;
    final double edgeInset = 0.5 - halfLeaf;
    final double faceInset = -0.5 + halfLeaf;
    return new Vec3d(
        0.5 - opening.getOffsetX() * edgeInset + facing.getOffsetX() * faceInset,
        0.0,
        0.5 - opening.getOffsetZ() * edgeInset + facing.getOffsetZ() * faceInset);
  }

  private static Direction turnedTowards(final Direction facing) {
    return facing.rotateYClockwise();
  }
}
