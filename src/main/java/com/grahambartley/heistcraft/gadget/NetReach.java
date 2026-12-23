package com.grahambartley.heistcraft.gadget;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class NetReach {

  private static final float OPENS_TICKS = 4.0f;
  private static final double FOLDED = 0.25;
  private static final double OPEN = 0.95;

  private NetReach() {}

  public static double halfWidth(final float age) {
    return MathHelper.lerp(MathHelper.clamp(age / OPENS_TICKS, 0.0f, 1.0f), FOLDED, OPEN);
  }

  static boolean sweeps(final Box target, final Vec3d start, final Vec3d end, final double reach) {
    final Box near = target.expand(reach);
    return near.contains(start) || near.raycast(start, end).isPresent();
  }

  static Vec3d nearestOnPath(final Vec3d start, final Vec3d end, final Vec3d point) {
    final Vec3d path = end.subtract(start);
    final double length = path.lengthSquared();
    if (length == 0.0) {
      return start;
    }
    final double along = point.subtract(start).dotProduct(path) / length;
    return start.add(path.multiply(MathHelper.clamp(along, 0.0, 1.0)));
  }
}
