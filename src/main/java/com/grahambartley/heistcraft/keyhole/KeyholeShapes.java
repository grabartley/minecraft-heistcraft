package com.grahambartley.heistcraft.keyhole;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;

public final class KeyholeShapes {

  private static final VoxelShape FLOOR_ALONG_Z = Block.createCuboidShape(5, 0, 3, 11, 2, 13);
  private static final VoxelShape FLOOR_ALONG_X = Block.createCuboidShape(3, 0, 5, 13, 2, 11);
  private static final VoxelShape CEILING_ALONG_Z = Block.createCuboidShape(5, 14, 3, 11, 16, 13);
  private static final VoxelShape CEILING_ALONG_X = Block.createCuboidShape(3, 14, 5, 13, 16, 11);
  private static final Map<Direction, VoxelShape> WALL = new EnumMap<>(Direction.class);

  static {
    WALL.put(Direction.NORTH, Block.createCuboidShape(5, 3, 14, 11, 13, 16));
    WALL.put(Direction.SOUTH, Block.createCuboidShape(5, 3, 0, 11, 13, 2));
    WALL.put(Direction.WEST, Block.createCuboidShape(14, 3, 5, 16, 13, 11));
    WALL.put(Direction.EAST, Block.createCuboidShape(0, 3, 5, 2, 13, 11));
  }

  private KeyholeShapes() {}

  public static VoxelShape of(final BlockFace face, final Direction facing) {
    final boolean alongZ = facing.getAxis() == Direction.Axis.Z;
    return switch (face) {
      case FLOOR -> alongZ ? FLOOR_ALONG_Z : FLOOR_ALONG_X;
      case CEILING -> alongZ ? CEILING_ALONG_Z : CEILING_ALONG_X;
      case WALL -> WALL.get(facing);
    };
  }
}
