package com.grahambartley.heistcraft.client.render;

public final class LeafEasing {

  private LeafEasing() {}

  public static double smooth(final double progress) {
    final double clamped = Math.max(0.0, Math.min(1.0, progress));
    return clamped * clamped * (3.0 - 2.0 * clamped);
  }
}
