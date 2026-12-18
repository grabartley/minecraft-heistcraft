package com.grahambartley.heistcraft.config;

public record HeistConfig(int crewMaxSize, int suspicionGain) {

  public static final int DEFAULT_CREW_MAX_SIZE = 4;
  public static final int LOWEST_CREW_MAX_SIZE = 2;
  public static final int HIGHEST_CREW_MAX_SIZE = 8;
  public static final int DEFAULT_SUSPICION_GAIN = 100;
  public static final int LOWEST_SUSPICION_GAIN = 10;
  public static final int HIGHEST_SUSPICION_GAIN = 500;

  public static final HeistConfig DEFAULT =
      new HeistConfig(DEFAULT_CREW_MAX_SIZE, DEFAULT_SUSPICION_GAIN);

  public HeistConfig {
    crewMaxSize = Math.clamp(crewMaxSize, LOWEST_CREW_MAX_SIZE, HIGHEST_CREW_MAX_SIZE);
    suspicionGain = Math.clamp(suspicionGain, LOWEST_SUSPICION_GAIN, HIGHEST_SUSPICION_GAIN);
  }

  public HeistConfig withCrewMaxSize(final int updated) {
    return new HeistConfig(updated, suspicionGain);
  }

  public HeistConfig withSuspicionGain(final int updated) {
    return new HeistConfig(crewMaxSize, updated);
  }
}
