package com.grahambartley.moredoors.config;

public record SlidingDoorConfig(boolean slidingDoorsEnabled) {

  public static final boolean DEFAULT_SLIDING_DOORS_ENABLED = true;

  public static final SlidingDoorConfig DEFAULT =
      new SlidingDoorConfig(DEFAULT_SLIDING_DOORS_ENABLED);
}
