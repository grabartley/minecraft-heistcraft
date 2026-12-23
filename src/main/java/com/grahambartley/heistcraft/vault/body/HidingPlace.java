package com.grahambartley.heistcraft.vault.body;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public final class HidingPlace {

  static final int CLOSED_SIDES = 4;
  static final int WATER_DEPTH = 2;

  private HidingPlace() {}

  public static BlockPos cellOf(final Entity body) {
    return BlockPos.ofFloored(body.getBoundingBox().getCenter());
  }

  public static boolean hides(final BlockView world, final BlockPos cell) {
    return hides(closedSides(world, cell), waterDepth(world, cell));
  }

  static boolean hides(final int closedSides, final int waterDepth) {
    return closedSides >= CLOSED_SIDES || waterDepth >= WATER_DEPTH;
  }

  public static boolean closed(
      final BlockView world, final BlockPos cell, final Direction direction) {
    final BlockPos beside = cell.offset(direction);
    return fills(world, beside, direction.getOpposite()) || fills(world, cell, direction);
  }

  private static boolean fills(
      final BlockView world, final BlockPos pos, final Direction direction) {
    final BlockState state = world.getBlockState(pos);
    return state.isSideSolidFullSquare(world, pos, direction);
  }

  private static int closedSides(final BlockView world, final BlockPos cell) {
    int closed = 0;
    for (final Direction direction : Direction.values()) {
      if (closed(world, cell, direction)) {
        closed++;
      }
    }
    return closed;
  }

  private static int waterDepth(final BlockView world, final BlockPos cell) {
    int depth = 0;
    while (depth < WATER_DEPTH && world.getFluidState(cell.up(depth)).isIn(FluidTags.WATER)) {
      depth++;
    }
    return depth;
  }
}
