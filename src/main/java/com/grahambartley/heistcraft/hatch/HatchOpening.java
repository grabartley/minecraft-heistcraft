package com.grahambartley.heistcraft.hatch;

import net.minecraft.util.math.BlockPos;

public record HatchOpening(BlockPos corner, int sizeX, int sizeZ) {

  public int area() {
    return sizeX * sizeZ;
  }
}
