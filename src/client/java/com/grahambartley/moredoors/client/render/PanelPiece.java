package com.grahambartley.moredoors.client.render;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public record PanelPiece(BlockPos pos, Vec3d shift, double low, double high) {

  public PanelPiece {
    if (low < 0.0 || high > 1.0 || low >= high) {
      throw new IllegalArgumentException(
          "A piece of a cell runs from " + low + " to " + high + ", which is not inside it");
    }
  }

  public boolean isWholeCell() {
    return low == 0.0 && high == 1.0;
  }
}
