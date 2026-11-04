package com.grahambartley.moredoors.animation;

public final class DoorTravelTime {

  public static final double AUTHORED_LEAF_AREA = 2.0;
  public static final double SIZE_EXPONENT = 0.4;
  public static final int TICKS_PER_SECOND = 20;

  private DoorTravelTime() {}

  public static int ticks(final MotionClip clip) {
    return ticks(clip, 1, (int) AUTHORED_LEAF_AREA);
  }

  public static int ticks(final MotionClip clip, final int leafWidth, final int height) {
    final double scale = Math.pow(leafWidth * height / AUTHORED_LEAF_AREA, SIZE_EXPONENT);
    return Math.max(1, (int) Math.round(clip.seconds() * TICKS_PER_SECOND * scale));
  }
}
