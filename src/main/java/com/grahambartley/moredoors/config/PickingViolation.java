package com.grahambartley.moredoors.config;

public enum PickingViolation {
  DURATION_BELOW_FLOOR("more-doors.picking.duration_below_floor"),
  HARDER_METAL_PICKS_FASTER("more-doors.picking.harder_metal_picks_faster");

  private final String translationKey;

  PickingViolation(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
