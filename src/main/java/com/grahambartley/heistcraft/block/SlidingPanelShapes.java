package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.structure.SlidingPanel;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public final class SlidingPanelShapes {

  public static final double PANEL_NEAR = 6.5 / 16.0;
  public static final double PANEL_FAR = 9.5 / 16.0;

  private SlidingPanelShapes() {}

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
    final boolean acrossX = facing.getAxis() == Direction.Axis.Z;
    if (pocket.getAxis() == Direction.Axis.Y) {
      return acrossX
          ? VoxelShapes.cuboid(0.0, start, PANEL_NEAR, 1.0, end, PANEL_FAR)
          : VoxelShapes.cuboid(PANEL_NEAR, start, 0.0, PANEL_FAR, end, 1.0);
    }
    return acrossX
        ? VoxelShapes.cuboid(start, 0.0, PANEL_NEAR, end, 1.0, PANEL_FAR)
        : VoxelShapes.cuboid(PANEL_NEAR, 0.0, start, PANEL_FAR, 1.0, end);
  }

  public static VoxelShape middleShapeFor(final Direction facing, final int cover) {
    if (cover <= 0) {
      return VoxelShapes.empty();
    }
    final double each = Math.min(cover, SlidingPanel.FULL_COVER) / (2.0 * SlidingPanel.FULL_COVER);
    final boolean acrossX = facing.getAxis() == Direction.Axis.Z;
    return acrossX
        ? VoxelShapes.union(
            VoxelShapes.cuboid(0.0, 0.0, PANEL_NEAR, each, 1.0, PANEL_FAR),
            VoxelShapes.cuboid(1.0 - each, 0.0, PANEL_NEAR, 1.0, 1.0, PANEL_FAR))
        : VoxelShapes.union(
            VoxelShapes.cuboid(PANEL_NEAR, 0.0, 0.0, PANEL_FAR, 1.0, each),
            VoxelShapes.cuboid(PANEL_NEAR, 0.0, 1.0 - each, PANEL_FAR, 1.0, 1.0));
  }
}
