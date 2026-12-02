package com.grahambartley.heistcraft.config;

public record AutomaticDoorConfig(boolean enabled, int detectionDistance) {

  public static final boolean DEFAULT_ENABLED = true;
  public static final int NEAREST_DETECTION_DISTANCE = 1;
  public static final int FARTHEST_DETECTION_DISTANCE = 8;
  public static final int DEFAULT_DETECTION_DISTANCE = 3;

  public static final AutomaticDoorConfig DEFAULT =
      new AutomaticDoorConfig(DEFAULT_ENABLED, DEFAULT_DETECTION_DISTANCE);

  public AutomaticDoorConfig {
    detectionDistance =
        Math.max(
            NEAREST_DETECTION_DISTANCE, Math.min(FARTHEST_DETECTION_DISTANCE, detectionDistance));
  }

  public AutomaticDoorConfig withEnabled(final boolean updated) {
    return new AutomaticDoorConfig(updated, detectionDistance);
  }

  public AutomaticDoorConfig withDetectionDistance(final int updated) {
    return new AutomaticDoorConfig(enabled, updated);
  }
}
