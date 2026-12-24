package com.grahambartley.heistcraft.hearing;

import net.minecraft.util.math.BlockPos;

public final class Approach {

  static final double LEAST_PROGRESS = 1.0;

  private BlockPos headingFor;
  private double leftBefore;

  public boolean isStuck(final BlockPos to, final double left) {
    final boolean stuck = isHeadingFor(to) && left > leftBefore - LEAST_PROGRESS;
    headingFor = to;
    leftBefore = left;
    return stuck;
  }

  boolean isHeadingFor(final BlockPos to) {
    return to.equals(headingFor);
  }

  public void reset() {
    headingFor = null;
  }
}
