package com.grahambartley.moredoors.config;

public record SlidingDoorConfig(boolean slidingDoorsEnabled, int slideTicksPerBlock) {

  public static final boolean DEFAULT_SLIDING_DOORS_ENABLED = true;
  public static final int FASTEST_SLIDE_TICKS_PER_BLOCK = 4;
  public static final int SLOWEST_SLIDE_TICKS_PER_BLOCK = 40;
  public static final int DEFAULT_SLIDE_TICKS_PER_BLOCK = 10;

  public static final SlidingDoorConfig DEFAULT =
      new SlidingDoorConfig(DEFAULT_SLIDING_DOORS_ENABLED, DEFAULT_SLIDE_TICKS_PER_BLOCK);

  public SlidingDoorConfig {
    slideTicksPerBlock =
        Math.max(
            FASTEST_SLIDE_TICKS_PER_BLOCK,
            Math.min(SLOWEST_SLIDE_TICKS_PER_BLOCK, slideTicksPerBlock));
  }

  public SlidingDoorConfig withSlidingDoorsEnabled(final boolean updated) {
    return new SlidingDoorConfig(updated, slideTicksPerBlock);
  }

  public SlidingDoorConfig withSlideTicksPerBlock(final int updated) {
    return new SlidingDoorConfig(slidingDoorsEnabled, updated);
  }

  public double fullTravelTicks(final double travelBlocks) {
    return slidingDoorsEnabled ? slideTicksPerBlock * travelBlocks : 0.0;
  }
}
