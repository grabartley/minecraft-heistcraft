package com.grahambartley.heistcraft.stealth;

import com.grahambartley.shared.awareness.api.Gaze;
import net.minecraft.util.math.Vec3d;

public final class UnawareRules {

  public static final double BACK_DEGREES = 60.0;
  public static final int FORGOTTEN_TICKS = 100;
  private static final double HALF_TURN = 180.0;

  private UnawareRules() {}

  public static boolean fromBehind(final Vec3d eye, final float facing, final Vec3d from) {
    return Math.abs(new Gaze(eye, facing, 0.0f).yawOffTo(from)) >= HALF_TURN - BACK_DEGREES;
  }

  public static boolean forgotten(final long lastSeen, final long now) {
    return now < lastSeen || now - lastSeen > FORGOTTEN_TICKS;
  }
}
