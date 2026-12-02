package com.grahambartley.heistcraft.config;

public record SlidingDoorConfig(boolean slidingDoorsEnabled, AutomaticDoorConfig automatic) {

  public static final boolean DEFAULT_SLIDING_DOORS_ENABLED = true;

  public static final SlidingDoorConfig DEFAULT =
      new SlidingDoorConfig(DEFAULT_SLIDING_DOORS_ENABLED);

  public SlidingDoorConfig {
    automatic = automatic == null ? AutomaticDoorConfig.DEFAULT : automatic;
  }

  public SlidingDoorConfig(final boolean slidingDoorsEnabled) {
    this(slidingDoorsEnabled, AutomaticDoorConfig.DEFAULT);
  }

  public SlidingDoorConfig withSlidingDoorsEnabled(final boolean updated) {
    return new SlidingDoorConfig(updated, automatic);
  }

  public SlidingDoorConfig withAutomatic(final AutomaticDoorConfig updated) {
    return new SlidingDoorConfig(slidingDoorsEnabled, updated);
  }

  public boolean opensAutomaticDoorsOnApproach() {
    return slidingDoorsEnabled && automatic.enabled();
  }
}
