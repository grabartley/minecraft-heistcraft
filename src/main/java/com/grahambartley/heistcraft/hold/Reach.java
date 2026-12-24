package com.grahambartley.heistcraft.hold;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

public final class Reach {

  private Reach() {}

  public static double gap(final Box one, final Box other) {
    return Math.sqrt(
        MathHelper.square(apart(one.minX, one.maxX, other.minX, other.maxX))
            + MathHelper.square(apart(one.minY, one.maxY, other.minY, other.maxY))
            + MathHelper.square(apart(one.minZ, one.maxZ, other.minZ, other.maxZ)));
  }

  private static double apart(
      final double min, final double max, final double otherMin, final double otherMax) {
    return Math.max(0.0, Math.max(otherMin - max, min - otherMax));
  }
}
