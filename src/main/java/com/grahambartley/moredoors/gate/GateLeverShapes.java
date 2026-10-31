package com.grahambartley.moredoors.gate;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;

public final class GateLeverShapes {

  private static final VoxelShape FLOOR_ALONG_Z = Block.createCuboidShape(4, 0, 2, 12, 10, 14);
  private static final VoxelShape FLOOR_ALONG_X = Block.createCuboidShape(2, 0, 4, 14, 10, 12);
  private static final VoxelShape CEILING_ALONG_Z = Block.createCuboidShape(4, 6, 2, 12, 16, 14);
  private static final VoxelShape CEILING_ALONG_X = Block.createCuboidShape(2, 6, 4, 14, 16, 12);
  private static final Map<Direction, VoxelShape> WALL = new EnumMap<>(Direction.class);

  static {
    WALL.put(Direction.NORTH, Block.createCuboidShape(4, 2, 6, 12, 14, 16));
    WALL.put(Direction.SOUTH, Block.createCuboidShape(4, 2, 0, 12, 14, 10));
    WALL.put(Direction.WEST, Block.createCuboidShape(6, 2, 4, 16, 14, 12));
    WALL.put(Direction.EAST, Block.createCuboidShape(0, 2, 4, 10, 14, 12));
  }

  private GateLeverShapes() {}

  public static VoxelShape of(final BlockFace face, final Direction facing) {
    final boolean alongZ = facing.getAxis() == Direction.Axis.Z;
    return switch (face) {
      case FLOOR -> alongZ ? FLOOR_ALONG_Z : FLOOR_ALONG_X;
      case CEILING -> alongZ ? CEILING_ALONG_Z : CEILING_ALONG_X;
      case WALL -> WALL.get(facing);
    };
  }
}
