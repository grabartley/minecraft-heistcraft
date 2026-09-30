package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.structure.SlidingPanel;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public final class SlidingPanelShapes {

  public static final double PANEL_NEAR = 6.5 / 16.0;
  public static final double PANEL_FAR = 9.5 / 16.0;

  private SlidingPanelShapes() {}

  public static VoxelShape shapeFor(final BlockState state) {
    return shapeFor(
        state.get(DoorBlock.FACING),
        SlidingPockets.pocketDirection(state),
        state.get(SlidingDoorBlock.COVER));
  }

  public static VoxelShape shapeFor(
      final Direction facing, final Direction pocket, final int cover) {
    if (cover <= 0) {
      return VoxelShapes.empty();
    }
    final double covered =
        Math.min(cover, SlidingPanel.FULL_COVER) / (double) SlidingPanel.FULL_COVER;
    final double start =
        pocket.getDirection() == Direction.AxisDirection.NEGATIVE ? 0.0 : 1.0 - covered;
    final double end = start + covered;
    return facing.getAxis() == Direction.Axis.Z
        ? VoxelShapes.cuboid(start, 0.0, PANEL_NEAR, end, 1.0, PANEL_FAR)
        : VoxelShapes.cuboid(PANEL_NEAR, 0.0, start, PANEL_FAR, 1.0, end);
  }
}
