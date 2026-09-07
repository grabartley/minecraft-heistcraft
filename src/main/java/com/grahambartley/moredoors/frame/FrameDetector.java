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
    Candidate best = Candidate.NONE;
    int bestStart = 0;

    for (int start = Math.max(0, clickedColumn - reach()); start <= clickedColumn; start++) {
      int height = limits.maxDoorHeight();
      final int lastEnd = Math.min(heights.length - 1, start + reach());
      for (int end = start; end <= lastEnd; end++) {
        height = Math.min(height, heights[end]);
        if (height < limits.minDoorHeight()) {
          break;
        }
        if (end < clickedColumn || end - start + 1 < limits.minDoorWidth()) {
          continue;
        }
        final Candidate candidate =
            new Candidate(end - start + 1, height, Math.abs(2 * clickedColumn - start - end));
        if (candidate.beats(best)) {
          best = candidate;
          bestStart = start;
        }
      }
    }

    if (best.equals(Candidate.NONE)) {
      return new FrameDetection.Refused(RefusalReason.OPENING_TOO_SMALL);
    }
    final BlockPos origin = base.offset(widthDirection, bestStart - clickedColumn);
    return new FrameDetection.Detected(new Opening(origin, facing, best.width(), best.height()));
  }

  private record Candidate(int width, int height, int offCentre) {

    private static final Candidate NONE = new Candidate(0, 0, Integer.MAX_VALUE);

    int area() {
      return width * height;
    }

    boolean beats(final Candidate other) {
      if (area() != other.area()) {
        return area() > other.area();
      }
      if (width != other.width) {
        return width > other.width;
      }
      return offCentre < other.offCentre;
    }
  }

  private record Spread(int back, int forward) {

    int width() {
      return back + forward + 1;
    }
  }
}
