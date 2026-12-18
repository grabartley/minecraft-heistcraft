package com.grahambartley.heistcraft.config;

public record HeistConfig(int crewMaxSize) {

  public static final int DEFAULT_CREW_MAX_SIZE = 4;
  public static final int LOWEST_CREW_MAX_SIZE = 2;
  public static final int HIGHEST_CREW_MAX_SIZE = 8;

  public static final HeistConfig DEFAULT = new HeistConfig(DEFAULT_CREW_MAX_SIZE);

  public HeistConfig {
    crewMaxSize = Math.clamp(crewMaxSize, LOWEST_CREW_MAX_SIZE, HIGHEST_CREW_MAX_SIZE);
  }

  public HeistConfig withCrewMaxSize(final int updated) {
    return new HeistConfig(updated);
  }
}
