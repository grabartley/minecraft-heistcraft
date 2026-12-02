package com.grahambartley.heistcraft.frame;

import com.grahambartley.heistcraft.config.MultiBlockConfig;
import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class FrameDetector {

  private final MultiBlockConfig limits;

  private FrameDetector(final MultiBlockConfig limits) {
    this.limits = limits;
  }

  public static FrameDetection detect(
      final OpeningSpace space,
      final BlockPos clicked,
      final Direction facing,
      final MultiBlockConfig limits) {
    return new FrameDetector(limits).resolve(space, clicked, facing);
  }

  private FrameDetection resolve(
      final OpeningSpace space, final BlockPos clicked, final Direction facing) {
    final Direction widthDirection = DoorOrientation.widthDirection(facing);
    if (!space.isOpen(clicked)) {
      return new FrameDetection.Refused(RefusalReason.NOT_AN_OPENING);
    }

    final Optional<BlockPos> floor = floorUnder(space, clicked);
    if (floor.isEmpty()) {
      return new FrameDetection.Refused(RefusalReason.NO_GROUND_IN_REACH);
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
    int back = 0;
    while (back < reach() && isWalkable(space, base.offset(widthDirection, -(back + 1)))) {
      back++;
    }
    int forward = 0;
    while (forward < reach() && isWalkable(space, base.offset(widthDirection, forward + 1))) {
      forward++;
    }
    return new Spread(back, forward);
  }

  private int reach() {
    return limits.maxDoorWidth() - 1;
  }

  private boolean isWalkable(final OpeningSpace space, final BlockPos bottom) {
    if (space.isOpen(bottom.down())) {
      return false;
    }
    for (int row = 0; row < limits.minDoorHeight(); row++) {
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

  private FrameDetection largestRectangle(
      final BlockPos base,
      final Direction widthDirection,
      final Direction facing,
      final int clickedColumn,
      final int[] heights) {
    return RectangleSearch.largest(
            heights,
            clickedColumn,
            new RectangleSearch.Limits(
                limits.minDoorWidth(),
                limits.maxDoorWidth(),
                limits.minDoorHeight(),
                limits.maxDoorHeight()))
        .<FrameDetection>map(
            found ->
                new FrameDetection.Detected(
                    new Opening(
                        base.offset(widthDirection, found.start() - clickedColumn),
                        facing,
                        found.width(),
                        found.height())))
        .orElseGet(() -> new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL));
  }

  private record Spread(int back, int forward) {

    int width() {
      return back + forward + 1;
    }
  }
}
