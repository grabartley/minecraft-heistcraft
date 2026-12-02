package com.grahambartley.heistcraft.animation;

import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.LeafBand;

public final class DoorTravelTime {

  public static final int AUTHORED_WIDTH = 1;
  public static final int AUTHORED_HEIGHT = 2;
  public static final double SIZE_EXPONENT = 0.4;
  public static final int TICKS_PER_SECOND = 20;

  private DoorTravelTime() {}

  public static int ticks(final MotionClip clip) {
    return ticks(clip, AUTHORED_WIDTH, AUTHORED_HEIGHT);
  }

  public static int ticks(
      final MotionClip clip, final DoorStructure structure, final LeafBand band) {
    return ticks(clip, structure.leafWidth(0), band.rows());
  }

  public static int ticks(final MotionClip clip, final int leafWidth, final int height) {
    final double scale =
        Math.pow((double) (leafWidth * height) / (AUTHORED_WIDTH * AUTHORED_HEIGHT), SIZE_EXPONENT);
    return Math.max(1, (int) Math.round(clip.seconds() * TICKS_PER_SECOND * scale));
  }
}
