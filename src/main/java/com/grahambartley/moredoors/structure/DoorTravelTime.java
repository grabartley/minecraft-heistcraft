package com.grahambartley.moredoors.structure;

public final class DoorTravelTime {

  public static final int SETTLE_TICKS = 2;
  public static final int TICKS_PER_BLOCK_WIDE = 3;
  public static final int TICKS_PER_BLOCK_HIGH = 1;
  public static final int HEAVY_FACTOR = 3;

  private DoorTravelTime() {}

  public static int swingTicks(final int leafWidth, final int height) {
    if (leafWidth < 1 || height < 1) {
      throw new IllegalArgumentException(
          "A moving leaf is at least one block, not " + leafWidth + "x" + height);
    }
    return SETTLE_TICKS + TICKS_PER_BLOCK_WIDE * leafWidth + TICKS_PER_BLOCK_HIGH * height;
  }

  public static int heavyTicks(final int width, final int height) {
    return HEAVY_FACTOR * swingTicks(width, height);
  }
}
