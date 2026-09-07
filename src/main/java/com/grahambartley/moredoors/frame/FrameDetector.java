package com.grahambartley.moredoors.frame;

import com.grahambartley.moredoors.config.MultiBlockConfig;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class FrameDetector {

  private final MultiBlockConfig limits;

  public FrameDetector(final MultiBlockConfig limits) {
    this.limits = limits;
  }

  public Optional<Opening> detect(
      final OpeningSpace space, final BlockPos clicked, final Direction facing) {
    if (!space.isOpen(clicked)) {
      return Optional.empty();
    }

    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    final BlockPos base = floorOf(space, clicked);
    final Spread spread = spread(space, base, widthDirection);
    final BlockPos origin = base.offset(widthDirection, -spread.back());
    final int height = shortestColumn(space, origin, widthDirection, spread.width());

    if (height < MultiBlockConfig.MIN_DOOR_HEIGHT) {
      return Optional.empty();
    }
    return Optional.of(new Opening(origin, facing, spread.width(), height));
  }

  private BlockPos floorOf(final OpeningSpace space, final BlockPos clicked) {
    BlockPos base = clicked;
    for (int step = 1; step < limits.maxDoorHeight(); step++) {
      final BlockPos below = clicked.down(step);
      if (!space.isOpen(below)) {
        break;
      }
      base = below;
    }
    return base;
  }

  private Spread spread(
      final OpeningSpace space, final BlockPos base, final Direction widthDirection) {
    final int maxWidth = limits.maxDoorWidth();
    int back = 0;
    int forward = 0;
    while (back + forward + 1 < maxWidth) {
      boolean grew = false;
      if (isWalkable(space, base.offset(widthDirection, -(back + 1)))) {
        back++;
        grew = true;
      }
      if (back + forward + 1 < maxWidth
          && isWalkable(space, base.offset(widthDirection, forward + 1))) {
        forward++;
        grew = true;
      }
      if (!grew) {
        break;
      }
    }
    return new Spread(back, forward);
  }

  private boolean isWalkable(final OpeningSpace space, final BlockPos bottom) {
    for (int row = 0; row < MultiBlockConfig.MIN_DOOR_HEIGHT; row++) {
      if (!space.isOpen(bottom.up(row))) {
        return false;
      }
    }
    return true;
  }

  private int shortestColumn(
      final OpeningSpace space,
      final BlockPos origin,
      final Direction widthDirection,
      final int width) {
    int shortest = limits.maxDoorHeight();
    for (int column = 0; column < width && shortest >= MultiBlockConfig.MIN_DOOR_HEIGHT; column++) {
      final BlockPos bottom = origin.offset(widthDirection, column);
      int open = 0;
      while (open < shortest && space.isOpen(bottom.up(open))) {
        open++;
      }
      shortest = open;
    }
    return shortest;
  }

  private record Spread(int back, int forward) {

    int width() {
      return back + forward + 1;
    }
  }
}
