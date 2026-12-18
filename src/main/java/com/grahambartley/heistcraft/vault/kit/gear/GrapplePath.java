package com.grahambartley.heistcraft.vault.kit.gear;

import net.minecraft.util.math.Vec3d;

public final class GrapplePath {

  public static final double RANGE = 24.0;
  public static final int COOLDOWN_TICKS = 40;
  public static final int LONGEST_PULL_TICKS = 19;
  private static final double SPEED = 1.5;
  private static final int SHORTEST_PULL_TICKS = 4;
  private static final double ARRIVED = 0.35;

  private GrapplePath() {}

  public static int pullTicks(final Vec3d from, final Vec3d to) {
    final int ticks = (int) Math.ceil(from.distanceTo(to) / SPEED);
    return Math.clamp(ticks, SHORTEST_PULL_TICKS, LONGEST_PULL_TICKS);
  }

  public static Vec3d step(final Vec3d at, final Vec3d to, final int ticksLeft) {
    if (ticksLeft <= 0 || arrived(at, to)) {
      return Vec3d.ZERO;
    }
    return to.subtract(at).multiply(1.0 / ticksLeft);
  }

  public static boolean arrived(final Vec3d at, final Vec3d to) {
    return at.squaredDistanceTo(to) <= ARRIVED * ARRIVED;
  }
}
