package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.config.HatchConfig;
import com.grahambartley.heistcraft.frame.OpeningSpace;
import com.grahambartley.heistcraft.frame.RectangleSearch;
import com.grahambartley.heistcraft.frame.RefusalReason;
import net.minecraft.util.math.BlockPos;

public final class HatchDetector {

  private final OpeningSpace space;
  private final BlockPos clicked;
  private final HatchConfig limits;
  private final int reach;

  private HatchDetector(
      final OpeningSpace space, final BlockPos clicked, final HatchConfig limits) {
    this.space = space;
    this.clicked = clicked;
    this.limits = limits;
    this.reach = limits.maxHatchSize() - 1;
  }

  public static HatchDetection detect(
      final OpeningSpace space, final BlockPos clicked, final HatchConfig limits) {
    return new HatchDetector(space, clicked, limits).resolve();
  }

  private HatchDetection resolve() {
    if (!space.isOpen(clicked)) {
      return new HatchDetection.Refused(RefusalReason.NOT_AN_OPENING);
    }
    if (!space.isOpen(clicked.up())) {
      return new HatchDetection.Refused(RefusalReason.HATCH_NEEDS_OPEN_SPACE_ABOVE);
    }
    if (!hasFloorInReach()) {
      return new HatchDetection.Refused(RefusalReason.NO_FLOOR_FOR_HATCH);
    }
    HatchOpening best = null;
    int bestOffCentre = Integer.MAX_VALUE;
    for (int back = 0; back <= reach; back++) {
      final int[] depths = depthsFrom(back);
      final var found =
          RectangleSearch.largest(
              depths,
              reach,
              new RectangleSearch.Limits(
                  limits.minHatchSize(),
                  limits.maxHatchSize(),
                  Math.max(limits.minHatchSize(), back + 1),
                  limits.maxHatchSize()));
      if (found.isEmpty()) {
        continue;
      }
      final RectangleSearch.Found rectangle = found.get();
      final int offCentre = rectangle.offCentre() + Math.abs(2 * back - rectangle.height() + 1);
      if (best == null
          || rectangle.area() > best.area()
          || (rectangle.area() == best.area() && offCentre < bestOffCentre)) {
        best =
            new HatchOpening(
                clicked.add(rectangle.start() - reach, 0, -back),
                rectangle.width(),
                rectangle.height());
        bestOffCentre = offCentre;
      }
    }
    return best == null
        ? new HatchDetection.Refused(RefusalReason.OPENING_TOO_SMALL)
        : new HatchDetection.Detected(best);
  }

  private boolean hasFloorInReach() {
    final int bound = reach + 1;
    for (int x = -bound; x <= bound; x++) {
      for (int z = -bound; z <= bound; z++) {
        final BlockPos cell = clicked.add(x, 0, z);
        if (!space.isOpen(cell) && space.isOpen(cell.up())) {
          return true;
        }
      }
    }
    return false;
  }

  private int[] depthsFrom(final int back) {
    final int[] depths = new int[2 * reach + 1];
    for (int column = 0; column < depths.length; column++) {
      final BlockPos start = clicked.add(column - reach, 0, -back);
      int depth = 0;
      while (depth < limits.maxHatchSize() && canHoldHatch(start.south(depth))) {
        depth++;
      }
      depths[column] = depth;
    }
    return depths;
  }

  private boolean canHoldHatch(final BlockPos cell) {
    return space.isOpen(cell) && space.isOpen(cell.up());
  }
}
