package com.grahambartley.heistcraft.client.render;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public record PanelPiece(BlockPos pos, Vec3d shift, CellCut cut, boolean fixed) {

  public static PanelPiece moving(final BlockPos pos, final Vec3d shift, final CellCut cut) {
    return new PanelPiece(pos, shift, cut, false);
  }

  public static PanelPiece head(final BlockPos pos, final double depth) {
    return new PanelPiece(pos, Vec3d.ZERO, CellCut.rows(1.0 - depth, 1.0), true);
  }
}
