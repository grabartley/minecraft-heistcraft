package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.hatch.HatchShapes;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public record HatchLockPose(Vec3d offset, float yawDegrees, float pitchDegrees) {

  public static final double FROM_FREE_EDGE = 11.0 / 16.0;

  public static HatchLockPose of(final DoorStructure hatch, final LockFace face) {
    final TrapdoorLockPose lying = TrapdoorLockPose.of(hatch.facing(), true, false, face);
    final Direction columns = hatch.widthDirection();
    final Direction rows = hatch.rowDirection();
    final double out = hatch.leafWidth(0) - 0.5 - FROM_FREE_EDGE;
    final double along = (hatch.height() - 1) / 2.0;
    final double height =
        face == LockFace.FRONT
            ? 1.0 + LockPlacement.FACE_CLEARANCE
            : 1.0 - HatchShapes.LEAF_THICKNESS / 16.0 - LockPlacement.FACE_CLEARANCE;
    return new HatchLockPose(
        new Vec3d(
            0.5 + columns.getOffsetX() * out + rows.getOffsetX() * along,
            height,
            0.5 + columns.getOffsetZ() * out + rows.getOffsetZ() * along),
        lying.yawDegrees(),
        lying.pitchDegrees());
  }
}
