package com.grahambartley.moredoors.config;

public enum BoundsViolation {
  HEIGHT_BELOW_FLOOR("more-doors.bounds.height_below_floor"),
  WIDTH_BELOW_FLOOR("more-doors.bounds.width_below_floor"),
  MIN_HEIGHT_ABOVE_MAX_HEIGHT("more-doors.bounds.min_height_above_max_height"),
  MIN_WIDTH_ABOVE_MAX_WIDTH("more-doors.bounds.min_width_above_max_width");

  private final String translationKey;

  BoundsViolation(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
