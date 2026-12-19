package com.grahambartley.heistcraft.explosive;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class ThrownSpin {

  public static final double TUMBLE_PER_TICK = 0.5;
  public static final double STILL = 1.0e-3;
  private static final float QUARTER_TURN = 90.0f;
  private static final float HALF_TURN = 180.0f;

  private float yaw;
  private boolean aimed;
  private int sense = 1;
  private double tumbled;
  private double lastTumbled;
  private double rolled;
  private double lastRolled;

  public void aim(final Vec3d heading) {
    if (across(heading) >= STILL) {
      yaw = yawOf(heading);
      aimed = true;
    }
  }

  public void advance(final Vec3d moved, final boolean rolling) {
    lastTumbled = tumbled;
    lastRolled = rolled;
    final double along = across(moved);
    if (along >= STILL) {
      final float heading = yawOf(moved);
      if (!aimed) {
        yaw = heading;
        aimed = true;
      }
      sense = Math.abs(MathHelper.wrapDegrees(heading - yaw)) <= QUARTER_TURN ? 1 : -1;
      yaw = sense > 0 ? heading : MathHelper.wrapDegrees(heading + HALF_TURN);
    }
    if (rolling) {
      rolled += sense * along;
    } else {
      tumbled += sense * TUMBLE_PER_TICK;
    }
  }

  public float yaw() {
    return yaw;
  }

  public double turned(final float tickDelta, final double radius) {
    return MathHelper.lerp(tickDelta, lastTumbled, tumbled)
        + MathHelper.lerp(tickDelta, lastRolled, rolled) / radius;
  }

  private static double across(final Vec3d motion) {
    return Math.hypot(motion.x, motion.z);
  }

  private static float yawOf(final Vec3d motion) {
    return (float) Math.toDegrees(Math.atan2(-motion.x, motion.z));
  }
}
