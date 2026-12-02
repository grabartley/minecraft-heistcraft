package com.grahambartley.heistcraft.config;

public enum PickTier {
  GOLD("gold", 40),
  COPPER("copper", 60),
  IRON("iron", 100),
  DIAMOND("diamond", 160);

  private final String optionName;
  private final int defaultTicks;

  PickTier(final String optionName, final int defaultTicks) {
    this.optionName = optionName;
    this.defaultTicks = defaultTicks;
  }

  public String optionName() {
    return optionName;
  }

  public int defaultTicks() {
    return defaultTicks;
  }

  public int readFrom(final PickDurations durations) {
    return switch (this) {
      case GOLD -> durations.goldTicks();
      case COPPER -> durations.copperTicks();
      case IRON -> durations.ironTicks();
      case DIAMOND -> durations.diamondTicks();
    };
  }

  public PickDurations setOn(final PickDurations durations, final int ticks) {
    return switch (this) {
      case GOLD ->
          new PickDurations(
              ticks, durations.copperTicks(), durations.ironTicks(), durations.diamondTicks());
      case COPPER ->
          new PickDurations(
              durations.goldTicks(), ticks, durations.ironTicks(), durations.diamondTicks());
      case IRON ->
          new PickDurations(
              durations.goldTicks(), durations.copperTicks(), ticks, durations.diamondTicks());
      case DIAMOND ->
          new PickDurations(
              durations.goldTicks(), durations.copperTicks(), durations.ironTicks(), ticks);
    };
  }
}
