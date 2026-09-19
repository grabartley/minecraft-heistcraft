package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.frame.DoorOrientation;
import com.grahambartley.moredoors.structure.DoorHinges;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class LockPlacement {

  public static final double HANDLE_HEIGHT = 1.0;
  public static final double EDGE_INSET = 0.22;
  public static final double FACE_CLEARANCE = 0.53;

  private LockPlacement() {}

  public static Direction openingDirection(final Direction facing, final DoorHinge hinge) {
    final Direction width = DoorOrientation.widthDirection(facing);
    return hinge == DoorHinges.hingedAtFirstColumn(facing) ? width : width.getOpposite();
  }

  public static Vec3d offsetFrom(
      final Direction facing, final DoorHinge hinge, final int leafWidth) {
    if (leafWidth < 1) {
      throw new IllegalArgumentException("A leaf carrying a lock is at least one block wide");
    }
    final Direction opening = openingDirection(facing, hinge);
    final double along = leafWidth - 0.5 - EDGE_INSET;
    return new Vec3d(
        0.5 + opening.getOffsetX() * along + facing.getOffsetX() * FACE_CLEARANCE,
        HANDLE_HEIGHT,
        0.5 + opening.getOffsetZ() * along + facing.getOffsetZ() * FACE_CLEARANCE);
  }
}
