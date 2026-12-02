package com.grahambartley.heistcraft.advancement;

import net.minecraft.util.math.BlockPos;

public record DrawbridgeCrossing(
    BlockPos origin, int nearestRow, int farthestRow, boolean overWater) {

  public static DrawbridgeCrossing startingAt(
      final BlockPos origin, final int row, final boolean overWater) {
    return new DrawbridgeCrossing(origin, row, row, overWater);
  }

  public DrawbridgeCrossing steppedOn(final int row, final boolean water) {
    return new DrawbridgeCrossing(
        origin, Math.min(nearestRow, row), Math.max(farthestRow, row), overWater || water);
  }

  public boolean spans(final int deckLength) {
    return overWater && nearestRow == 0 && farthestRow >= deckLength - 1;
  }
}
