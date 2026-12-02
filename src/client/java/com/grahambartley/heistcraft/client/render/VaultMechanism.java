package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.block.VaultSwing;

public final class VaultMechanism {

  public static final double WHEEL_TURNS_DEGREES = 720.0;
  public static final double BOLT_TRAVEL = 4.0 / 16.0;
  public static final double GROWTH_PER_BLOCK = 0.5;

  private VaultMechanism() {}

  public static float wheelDegreesAt(final double progress) {
    return (float) (WHEEL_TURNS_DEGREES * LeafEasing.smooth(progress / VaultSwing.WHEEL_ENDS));
  }

  public static double boltDrawnAt(final double progress) {
    return BOLT_TRAVEL
        * LeafEasing.smooth(
            (progress - VaultSwing.WHEEL_ENDS) / (VaultSwing.BOLTS_END - VaultSwing.WHEEL_ENDS));
  }

  public static float wheelScale(final int leafWidth, final int height) {
    return (float) (1.0 + (Math.min(leafWidth, height) - 1) * GROWTH_PER_BLOCK);
  }
}
