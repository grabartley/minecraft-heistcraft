package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.SwingLeaf;
import net.minecraft.util.math.BlockPos;

public record RunningLeaf(BlockPos key, SwingLeaf leaf, double startTick) {

  public static final int HOLD_TICKS = 2;

  public float degreesAt(final double now) {
    return leaf.degreesAt(LeafEasing.smooth(leaf.progressAt(now - startTick)));
  }

  public boolean isTurningAt(final double now) {
    return now - startTick < leaf.ticks();
  }

  public boolean isDrawnAt(final double now) {
    return now - startTick < leaf.ticks() + HOLD_TICKS;
  }

  public RunningLeaf carriedOnBy(final SwingLeaf next, final double now) {
    return new RunningLeaf(key, next.from(degreesAt(now)), now);
  }
}
