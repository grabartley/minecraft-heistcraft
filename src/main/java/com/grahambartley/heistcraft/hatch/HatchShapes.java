package com.grahambartley.heistcraft.hatch;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public final class HatchShapes {

  public static final double LEAF_THICKNESS = 3.0;

  private static final double FULL = 16.0;
  private static final double RAIL_HEIGHT = 2.0;
  private static final double RAIL_WIDTH = 2.0;

  private static final VoxelShape SHUT =
      Block.createCuboidShape(0.0, FULL - LEAF_THICKNESS, 0.0, FULL, FULL, FULL);

  private static final Map<Direction, VoxelShape> STANDING = new EnumMap<>(Direction.class);
  private static final Map<Direction, VoxelShape> RAILS = new EnumMap<>(Direction.class);

  static {
    for (final Direction columns : Direction.Type.HORIZONTAL) {
      STANDING.put(columns, alongHingeEdge(columns, LEAF_THICKNESS, 0.0, FULL));
      RAILS.put(columns, alongHingeEdge(columns, RAIL_WIDTH, FULL - RAIL_HEIGHT, FULL));
    }
  }

  private HatchShapes() {}

  public static VoxelShape shut() {
    return SHUT;
  }

  public static VoxelShape standing(final Direction columns) {
    return STANDING.get(columns);
  }

  public static VoxelShape rail(final Direction columns) {
    return RAILS.get(columns);
  }

  public static VoxelShape moving(final Direction columns) {
    return VoxelShapes.union(SHUT, RAILS.get(columns));
  }

  private static VoxelShape alongHingeEdge(
      final Direction columns, final double depth, final double bottom, final double top) {
    return switch (columns) {
      case EAST -> Block.createCuboidShape(0.0, bottom, 0.0, depth, top, FULL);
      case WEST -> Block.createCuboidShape(FULL - depth, bottom, 0.0, FULL, top, FULL);
      case SOUTH -> Block.createCuboidShape(0.0, bottom, 0.0, FULL, top, depth);
      case NORTH -> Block.createCuboidShape(0.0, bottom, FULL - depth, FULL, top, FULL);
      default -> throw new IllegalArgumentException("A hatch is hinged on a level side");
    };
  }
}
