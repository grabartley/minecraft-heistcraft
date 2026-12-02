package com.grahambartley.heistcraft.config;

public enum BoundsViolation {
  HEIGHT_BELOW_FLOOR("heistcraft.bounds.height_below_floor"),
  WIDTH_BELOW_FLOOR("heistcraft.bounds.width_below_floor"),
  MIN_HEIGHT_ABOVE_MAX_HEIGHT("heistcraft.bounds.min_height_above_max_height"),
  MIN_WIDTH_ABOVE_MAX_WIDTH("heistcraft.bounds.min_width_above_max_width"),
  MIN_HATCH_ABOVE_MAX_HATCH("heistcraft.bounds.min_hatch_above_max_hatch"),
  HEAT_BANDS_OUT_OF_ORDER("heistcraft.bounds.heat_bands_out_of_order");

  private final String translationKey;

  BoundsViolation(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
