package com.grahambartley.heistcraft.client.render;

import net.minecraft.util.math.Vec3d;

public record PanelPiece(int column, int row, Vec3d shift, CellCut cut, boolean fixed) {

  public static PanelPiece moving(
      final int column, final int row, final Vec3d shift, final CellCut cut) {
    return new PanelPiece(column, row, shift, cut, false);
  }

  public static PanelPiece head(final int column, final int row, final double depth) {
    return new PanelPiece(column, row, Vec3d.ZERO, CellCut.rows(1.0 - depth, 1.0), true);
  }
}
