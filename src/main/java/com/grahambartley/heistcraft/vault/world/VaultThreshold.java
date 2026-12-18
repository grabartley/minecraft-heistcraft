package com.grahambartley.heistcraft.vault.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColumnPos;
import net.minecraft.util.math.Direction;

public record VaultThreshold(BlockPos floor, Direction out) {

  public ColumnPos outside() {
    final BlockPos step = floor.offset(out);
    return new ColumnPos(step.getX(), step.getZ());
  }

  public int lift(final int surface) {
    return surface - 1 - floor.getY();
  }
}
