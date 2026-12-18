package com.grahambartley.heistcraft.client.render.gear;

import net.minecraft.util.math.Vec3d;

public final class RopeStrip {

  public static final int SEGMENTS = 24;
  private static final float LIGHT_TWIST = 1.0f;
  private static final float DARK_TWIST = 0.72f;
  private static final double NEARLY_VERTICAL = 0.99;

  private RopeStrip() {}

  public static Vec3d across(final Vec3d along) {
    final Vec3d reference =
        Math.abs(along.y) > NEARLY_VERTICAL ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
    return along.crossProduct(reference).normalize();
  }

  public static float shade(final int segment) {
    return segment % 2 == 0 ? LIGHT_TWIST : DARK_TWIST;
  }
}
