package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.structure.DoorHinges;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class LockPlacement {

  public static final double HANDLE_HEIGHT = 1.0;
  public static final double EDGE_INSET = 0.22;
  public static final double LEAF_THICKNESS = 3.0 / 16.0;
  public static final double FACE_CLEARANCE = 0.03;

  private LockPlacement() {}

  public static Direction openingDirection(final Direction facing, final DoorHinge hinge) {
    final Direction width = DoorOrientation.widthDirection(facing);
    return hinge == DoorHinges.hingedAtFirstColumn(facing) ? width : width.getOpposite();
  }

  public static Vec3d offsetFrom(
      final Direction facing, final DoorHinge hinge, final int leafWidth) {
    return offsetFrom(facing, hinge, leafWidth, LockFace.FRONT);
  }

  public static Vec3d offsetFrom(
      final Direction facing, final DoorHinge hinge, final int leafWidth, final LockFace face) {
    if (leafWidth < 1) {
      throw new IllegalArgumentException("A leaf carrying a lock is at least one block wide");
    }
    final Direction opening = openingDirection(facing, hinge);
    final double along = leafWidth - 0.5 - EDGE_INSET;
    final double proud = proudFor(face);
    return new Vec3d(
        0.5 + opening.getOffsetX() * along + facing.getOffsetX() * proud,
        HANDLE_HEIGHT,
        0.5 + opening.getOffsetZ() * along + facing.getOffsetZ() * proud);
  }

  static double proudFor(final LockFace face) {
    return face == LockFace.FRONT ? LEAF_THICKNESS + FACE_CLEARANCE - 0.5 : -(0.5 + FACE_CLEARANCE);
  }
}
