package com.grahambartley.heistcraft.explosive;

import net.minecraft.util.math.Vec3d;

public final class FlashRules {

  public static final double RADIUS = 8.0;
  public static final int BLIND_TICKS = 80;
  public static final double FACING_DEGREES = 60.0;
  private static final double FACING_COSINE = Math.cos(Math.toRadians(FACING_DEGREES));

  private FlashRules() {}

  public static boolean faces(final Vec3d look, final Vec3d eyes, final Vec3d burst) {
    final Vec3d toBurst = burst.subtract(eyes);
    if (toBurst.lengthSquared() == 0.0) {
      return true;
    }
    return look.normalize().dotProduct(toBurst.normalize()) >= FACING_COSINE;
  }

  public static boolean reaches(final Vec3d eyes, final Vec3d burst) {
    return eyes.squaredDistanceTo(burst) <= RADIUS * RADIUS;
  }
}
