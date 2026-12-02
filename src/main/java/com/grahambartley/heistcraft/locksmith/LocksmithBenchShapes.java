package com.grahambartley.heistcraft.locksmith;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public final class LocksmithBenchShapes {

  private static final double BLOCK = 16;
  private static final int BENCH_TOP = 12;
  private static final int VISE_TOP = 15;
  private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

  static {
    for (final Direction facing : Direction.Type.HORIZONTAL) {
      SHAPES.put(
          facing,
          VoxelShapes.union(
              Block.createCuboidShape(0, 0, 0, BLOCK, BENCH_TOP, BLOCK),
              turned(facing, 1, BENCH_TOP, 13, 15, BLOCK, BLOCK),
              turned(facing, 9, BENCH_TOP, 1, 15, VISE_TOP, 8)));
    }
  }

  private LocksmithBenchShapes() {}

  public static VoxelShape of(final Direction facing) {
    return SHAPES.get(facing);
  }

  private static VoxelShape turned(
      final Direction facing,
      final double west,
      final double bottom,
      final double north,
      final double east,
      final double top,
      final double south) {
    return switch (facing) {
      case EAST -> Block.createCuboidShape(BLOCK - south, bottom, west, BLOCK - north, top, east);
      case SOUTH ->
          Block.createCuboidShape(
              BLOCK - east, bottom, BLOCK - south, BLOCK - west, top, BLOCK - north);
      case WEST -> Block.createCuboidShape(north, bottom, BLOCK - east, south, top, BLOCK - west);
      default -> Block.createCuboidShape(west, bottom, north, east, top, south);
    };
  }
}
