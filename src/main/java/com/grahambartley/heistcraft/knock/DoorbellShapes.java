package com.grahambartley.heistcraft.knock;

import net.minecraft.block.Block;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public final class DoorbellShapes {

  public static final double PLATE_HALF_WIDTH = 2.0;
  public static final double PLATE_HALF_HEIGHT = 3.0;
  public static final double PLATE_DEPTH = 1.0;
  public static final double BUTTON_HALF_SIZE = 1.0;
  public static final double BUTTON_DEPTH = 1.0;
  public static final double PRESSED_BUTTON_DEPTH = 0.5;

  private static final double CENTRE = 8.0;
  private static final double FULL = 16.0;

  private DoorbellShapes() {}

  public static VoxelShape of(final BlockFace face, final Direction facing, final boolean pressed) {
    final double buttonDepth = pressed ? PRESSED_BUTTON_DEPTH : BUTTON_DEPTH;
    return VoxelShapes.union(
        box(face, facing, PLATE_HALF_WIDTH, PLATE_HALF_HEIGHT, 0.0, PLATE_DEPTH),
        box(
            face,
            facing,
            BUTTON_HALF_SIZE,
            BUTTON_HALF_SIZE,
            PLATE_DEPTH,
            PLATE_DEPTH + buttonDepth));
  }

  private static VoxelShape box(
      final BlockFace face,
      final Direction facing,
      final double halfAcross,
      final double halfAlong,
      final double nearDepth,
      final double farDepth) {
    final boolean alongX = facing.getAxis() == Direction.Axis.X;
    return switch (face) {
      case FLOOR -> flat(alongX, halfAcross, halfAlong, nearDepth, farDepth);
      case CEILING -> flat(alongX, halfAcross, halfAlong, FULL - farDepth, FULL - nearDepth);
      case WALL -> wall(facing, halfAcross, halfAlong, nearDepth, farDepth);
    };
  }

  private static VoxelShape flat(
      final boolean alongX,
      final double halfAcross,
      final double halfAlong,
      final double low,
      final double high) {
    final double halfX = alongX ? halfAlong : halfAcross;
    final double halfZ = alongX ? halfAcross : halfAlong;
    return Block.createCuboidShape(
        CENTRE - halfX, low, CENTRE - halfZ, CENTRE + halfX, high, CENTRE + halfZ);
  }

  private static VoxelShape wall(
      final Direction facing,
      final double halfAcross,
      final double halfUp,
      final double nearDepth,
      final double farDepth) {
    final double low = CENTRE - halfUp;
    final double high = CENTRE + halfUp;
    final double left = CENTRE - halfAcross;
    final double right = CENTRE + halfAcross;
    return switch (facing) {
      case SOUTH -> Block.createCuboidShape(left, low, nearDepth, right, high, farDepth);
      case EAST -> Block.createCuboidShape(nearDepth, low, left, farDepth, high, right);
      case WEST ->
          Block.createCuboidShape(FULL - farDepth, low, left, FULL - nearDepth, high, right);
      default -> Block.createCuboidShape(left, low, FULL - farDepth, right, high, FULL - nearDepth);
    };
  }
}
