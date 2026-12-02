package com.grahambartley.heistcraft.block;

public final class VaultSwing {

  public static final double WHEEL_ENDS = 0.26;
  public static final double BOLTS_END = 0.36;
  public static final double LEAF_STARTS = 0.42;

  private static final int TICKS_PER_SECOND = 20;

  public enum Phase {
    WHEEL,
    BOLTS,
    PAUSE,
    LEAF
  }

  private VaultSwing() {}

  public static int ticksFor(final int seconds) {
    return seconds * TICKS_PER_SECOND;
  }

  public static double leafAt(final double progress) {
    final double leaf =
        Math.max(0.0, Math.min(1.0, (progress - LEAF_STARTS) / (1.0 - LEAF_STARTS)));
    return leaf * leaf * leaf * (leaf * (leaf * 6.0 - 15.0) + 10.0);
  }

  public static Phase phaseAt(final double progress) {
    if (progress < WHEEL_ENDS) {
      return Phase.WHEEL;
    }
    if (progress < BOLTS_END) {
      return Phase.BOLTS;
    }
    return progress < LEAF_STARTS ? Phase.PAUSE : Phase.LEAF;
  }
}
