package com.grahambartley.heistcraft.lock;

import net.minecraft.block.BlockState;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public record TrapdoorLockPose(Vec3d offset, float yawDegrees, float pitchDegrees) {

  public static final double HINGE_REACH = 11.0 / 16.0;
  public static final double LEAF_THICKNESS = 3.0 / 16.0;
  public static final float LAID_FLAT = 90.0f;

  public static TrapdoorLockPose of(final BlockState state, final LockFace face) {
    return of(
        state.get(TrapdoorBlock.FACING),
        state.get(TrapdoorBlock.HALF) == BlockHalf.TOP,
        state.get(TrapdoorBlock.OPEN),
        face);
  }

  public static TrapdoorLockPose of(
      final Direction facing, final boolean topHalf, final boolean open, final LockFace face) {
    final float yaw = -facing.asRotation() + face.turnDegrees();
    if (open) {
      return new TrapdoorLockPose(standing(facing, topHalf, face), yaw, 0.0f);
    }
    return new TrapdoorLockPose(
        lyingShut(facing, topHalf, face), yaw, face == LockFace.FRONT ? -LAID_FLAT : LAID_FLAT);
  }

  public BlockPos litCell(final BlockPos pos) {
    return BlockPos.ofFloored(Vec3d.of(pos).add(offset));
  }

  private static Vec3d lyingShut(
      final Direction facing, final boolean topHalf, final LockFace face) {
    final double leafBottom = topHalf ? 1.0 - LEAF_THICKNESS : 0.0;
    final double height =
        face == LockFace.FRONT
            ? leafBottom + LEAF_THICKNESS + LockPlacement.FACE_CLEARANCE
            : leafBottom - LockPlacement.FACE_CLEARANCE;
    final double towardsFreeEdge = HINGE_REACH - 0.5;
    return new Vec3d(
        0.5 + facing.getOffsetX() * towardsFreeEdge,
        height,
        0.5 + facing.getOffsetZ() * towardsFreeEdge);
  }

  private static Vec3d standing(
      final Direction facing, final boolean topHalf, final LockFace face) {
    final double proud =
        LockPlacement.proudFor(face, LockPlacement.LEAF_FRONT_DEPTH, LockPlacement.LEAF_BACK_DEPTH);
    return new Vec3d(
        0.5 + facing.getOffsetX() * proud,
        topHalf ? 1.0 - HINGE_REACH : HINGE_REACH,
        0.5 + facing.getOffsetZ() * proud);
  }
}
