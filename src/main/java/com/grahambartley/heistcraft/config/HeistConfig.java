package com.grahambartley.heistcraft.config;

public record HeistConfig(
    int crewMaxSize, int suspicionGain, int markSeconds, boolean interiorRerollEnabled) {

  public static final int DEFAULT_CREW_MAX_SIZE = 4;
  public static final int LOWEST_CREW_MAX_SIZE = 2;
  public static final int HIGHEST_CREW_MAX_SIZE = 8;
  public static final int DEFAULT_SUSPICION_GAIN = 100;
  public static final int LOWEST_SUSPICION_GAIN = 10;
  public static final int HIGHEST_SUSPICION_GAIN = 500;
  public static final int DEFAULT_MARK_SECONDS = 60;
  public static final int LOWEST_MARK_SECONDS = 10;
  public static final int HIGHEST_MARK_SECONDS = 600;
  public static final boolean DEFAULT_INTERIOR_REROLL_ENABLED = true;

  public static final HeistConfig DEFAULT =
      new HeistConfig(
          DEFAULT_CREW_MAX_SIZE,
          DEFAULT_SUSPICION_GAIN,
          DEFAULT_MARK_SECONDS,
          DEFAULT_INTERIOR_REROLL_ENABLED);

  public HeistConfig {
    crewMaxSize = Math.clamp(crewMaxSize, LOWEST_CREW_MAX_SIZE, HIGHEST_CREW_MAX_SIZE);
    suspicionGain = Math.clamp(suspicionGain, LOWEST_SUSPICION_GAIN, HIGHEST_SUSPICION_GAIN);
    markSeconds = Math.clamp(markSeconds, LOWEST_MARK_SECONDS, HIGHEST_MARK_SECONDS);
  }

  public HeistConfig withCrewMaxSize(final int updated) {
    return new HeistConfig(updated, suspicionGain, markSeconds, interiorRerollEnabled);
  }

  public HeistConfig withSuspicionGain(final int updated) {
    return new HeistConfig(crewMaxSize, updated, markSeconds, interiorRerollEnabled);
  }

  public HeistConfig withMarkSeconds(final int updated) {
    return new HeistConfig(crewMaxSize, suspicionGain, updated, interiorRerollEnabled);
  }

  public HeistConfig withInteriorRerollEnabled(final boolean updated) {
    return new HeistConfig(crewMaxSize, suspicionGain, markSeconds, updated);
  }
}
