package com.grahambartley.moredoors.frame;

import com.grahambartley.moredoors.config.MultiBlockConfig;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class FrameDetector {

  private final MultiBlockConfig limits;

  private FrameDetector(final MultiBlockConfig limits) {
    this.limits = limits;
  }

  public static Optional<Opening> detect(
      final OpeningSpace space,
      final BlockPos clicked,
      final Direction facing,
      final MultiBlockConfig limits) {
    return new FrameDetector(limits).resolve(space, clicked, facing);
  }

  private Optional<Opening> resolve(
      final OpeningSpace space, final BlockPos clicked, final Direction facing) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    if (!space.isOpen(clicked)) {
      return Optional.empty();
    }

    final Optional<BlockPos> floor = floorUnder(space, clicked);
    if (floor.isEmpty()) {
      return Optional.empty();
    }

    final BlockPos base = floor.get();
    final Spread spread = spread(space, base, widthDirection);
    final int[] heights = columnHeights(space, base, widthDirection, spread);
    return largestRectangle(base, widthDirection, facing, spread.back(), heights);
  }

  private Optional<BlockPos> floorUnder(final OpeningSpace space, final BlockPos clicked) {
    BlockPos base = clicked;
    for (int step = 0; step < limits.maxDoorHeight(); step++) {
      if (!space.isOpen(base.down())) {
        return Optional.of(base);
      }
      base = base.down();
    }
    return Optional.empty();
  }

  private Spread spread(
      final OpeningSpace space, final BlockPos base, final Direction widthDirection) {
    final int reach = limits.maxDoorWidth() - 1;
    int back = 0;
    while (back < reach && isWalkable(space, base.offset(widthDirection, -(back + 1)))) {
      back++;
    }
    int forward = 0;
    while (forward < reach && isWalkable(space, base.offset(widthDirection, forward + 1))) {
      forward++;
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

  private int[] columnHeights(
      final OpeningSpace space,
      final BlockPos base,
      final Direction widthDirection,
      final Spread spread) {
    final int[] heights = new int[spread.width()];
    for (int column = 0; column < heights.length; column++) {
      final BlockPos bottom = base.offset(widthDirection, column - spread.back());
      int open = 0;
      while (open < limits.maxDoorHeight() && space.isOpen(bottom.up(open))) {
        open++;
      }
      heights[column] = open;
    }
    return heights;
  }

  private Optional<Opening> largestRectangle(
      final BlockPos base,
      final Direction widthDirection,
      final Direction facing,
      final int clickedColumn,
      final int[] heights) {
    final int maxWidth = limits.maxDoorWidth();
    int bestArea = 0;
    int bestWidth = 0;
    int bestHeight = 0;
    int bestStart = 0;
    int bestOffset = Integer.MAX_VALUE;

    for (int start = Math.max(0, clickedColumn - maxWidth + 1); start <= clickedColumn; start++) {
      int height = limits.maxDoorHeight();
      final int lastEnd = Math.min(heights.length - 1, start + maxWidth - 1);
      for (int end = start; end <= lastEnd; end++) {
        height = Math.min(height, heights[end]);
        if (height < MultiBlockConfig.MIN_DOOR_HEIGHT) {
          break;
        }
        if (end < clickedColumn) {
          continue;
        }
        final int width = end - start + 1;
        final int area = width * height;
        final int offset = Math.abs(2 * clickedColumn - start - end);
        if (beats(area, width, offset, bestArea, bestWidth, bestOffset)) {
          bestArea = area;
          bestWidth = width;
          bestHeight = height;
          bestStart = start;
          bestOffset = offset;
        }
      }
    }

    if (bestArea == 0) {
      return Optional.empty();
    }
    final BlockPos origin = base.offset(widthDirection, bestStart - clickedColumn);
    return Optional.of(new Opening(origin, facing, bestWidth, bestHeight));
  }

  private static boolean beats(
      final int area,
      final int width,
      final int offset,
      final int bestArea,
      final int bestWidth,
      final int bestOffset) {
    if (area != bestArea) {
      return area > bestArea;
    }
    if (width != bestWidth) {
      return width > bestWidth;
    }
    return offset < bestOffset;
  }

  private record Spread(int back, int forward) {

    int width() {
      return back + forward + 1;
    }
  }
}
