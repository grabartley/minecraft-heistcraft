package com.grahambartley.heistcraft.frame;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record Opening(BlockPos origin, Direction facing, int width, int height) {

  public Direction widthDirection() {
    return DoorOrientation.widthDirection(facing);
  }

  public int size() {
    return width * height;
  }

  public List<BlockPos> positions() {
    final Direction widthDirection = widthDirection();
    final List<BlockPos> positions = new ArrayList<>(size());
    for (int column = 0; column < width; column++) {
      final BlockPos bottom = origin.offset(widthDirection, column);
      for (int row = 0; row < height; row++) {
        positions.add(bottom.up(row));
      }
    }
    return positions;
  }
}
