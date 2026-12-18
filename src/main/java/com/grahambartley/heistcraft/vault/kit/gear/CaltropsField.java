package com.grahambartley.heistcraft.vault.kit.gear;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class CaltropsField {

  public static final int LIFETIME_TICKS = 1200;
  public static final int SLOWNESS_TICKS = 60;
  public static final int SLOWNESS_AMPLIFIER = 1;
  private static final double HALF_WIDTH = 1.5;
  private static final double FEET_REACH = 0.5;

  private CaltropsField() {}

  public static Box around(final Vec3d ground) {
    return new Box(
        ground.x - HALF_WIDTH,
        ground.y - FEET_REACH,
        ground.z - HALF_WIDTH,
        ground.x + HALF_WIDTH,
        ground.y + FEET_REACH,
        ground.z + HALF_WIDTH);
  }

  public static boolean steppedOn(final Box field, final Vec3d feet, final boolean onGround) {
    return onGround && field.contains(feet);
  }
}
