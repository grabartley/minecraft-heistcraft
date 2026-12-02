package com.grahambartley.heistcraft.vault.failsafe;

import java.util.Collection;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public final class FillSweep {

  private FillSweep() {}

  public static double reach(final BlockPos cell, final BlockPos wayOut) {
    return Math.hypot(cell.getX() - wayOut.getX(), cell.getZ() - wayOut.getZ());
  }

  public static List<BlockPos> farStrip(
      final Collection<BlockPos> cells, final BlockPos wayOut, final double width) {
    final double farthest =
        cells.stream().mapToDouble(cell -> reach(cell, wayOut)).max().orElse(0.0);
    return cells.stream().filter(cell -> reach(cell, wayOut) > farthest - width).toList();
  }
}
