package com.grahambartley.moredoors.frame;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class OpeningSpaceFixture implements OpeningSpace {

  private final Set<BlockPos> open = new HashSet<>();
  private final Set<BlockPos> asked = new HashSet<>();

  public static OpeningSpaceFixture empty() {
    return new OpeningSpaceFixture();
  }

  public OpeningSpaceFixture openColumn(
      final BlockPos base, final Direction widthDirection, final int column, final int height) {
    final BlockPos bottom = base.offset(widthDirection, column);
    for (int row = 0; row < height; row++) {
      open.add(bottom.up(row));
    }
    return this;
  }

  public OpeningSpaceFixture openRectangle(
      final BlockPos origin, final Direction widthDirection, final int width, final int height) {
    for (int column = 0; column < width; column++) {
      openColumn(origin, widthDirection, column, height);
    }
    return this;
  }

  @Override
  public boolean isOpen(final BlockPos pos) {
    asked.add(pos);
    return open.contains(pos);
  }

  public int positionsInspected() {
    return asked.size();
  }
}
