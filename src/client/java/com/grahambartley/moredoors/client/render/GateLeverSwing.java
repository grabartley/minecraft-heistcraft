package com.grahambartley.moredoors.client.render;

public final class GateLeverSwing {

  public static final double PULL_TICKS = 6.0;
  public static final float THROW_DEGREES = 32.0f;

  private GateLeverSwing() {}

  public static float tiltDegrees(final boolean raised, final double ticksSinceSwing) {
    final float target = raised ? THROW_DEGREES : -THROW_DEGREES;
    final double moved = LeafEasing.smooth(ticksSinceSwing / PULL_TICKS);
    return (float) (-target + 2.0 * target * moved);
  }
}
