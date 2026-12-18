package com.grahambartley.heistcraft.explosive;

import net.minecraft.util.math.Vec3d;

public final class FlashRules {

  public static final double RADIUS = 8.0;
  public static final int BLIND_TICKS = 80;
  public static final double SIDEWAYS_DEGREES = 80.0;
  public static final double UP_DOWN_DEGREES = 60.0;
  private static final double FULL_TURN = 360.0;
  private static final double HALF_TURN = 180.0;

  private FlashRules() {}

  public static boolean faces(
      final float headYaw, final float pitch, final Vec3d eyes, final Vec3d burst) {
    final Vec3d toBurst = burst.subtract(eyes);
    final double flat = Math.sqrt(toBurst.x * toBurst.x + toBurst.z * toBurst.z);
    if (flat == 0.0 && toBurst.y == 0.0) {
      return true;
    }
    final double burstYaw = Math.toDegrees(Math.atan2(-toBurst.x, toBurst.z));
    final double burstPitch = -Math.toDegrees(Math.atan2(toBurst.y, flat));
    return Math.abs(turn(burstYaw - headYaw)) <= SIDEWAYS_DEGREES
        && Math.abs(burstPitch - pitch) <= UP_DOWN_DEGREES;
  }

  public static boolean reaches(final Vec3d eyes, final Vec3d burst) {
    return eyes.squaredDistanceTo(burst) <= RADIUS * RADIUS;
  }

  private static double turn(final double degrees) {
    final double wrapped = ((degrees + HALF_TURN) % FULL_TURN + FULL_TURN) % FULL_TURN;
    return wrapped - HALF_TURN;
  }
}
