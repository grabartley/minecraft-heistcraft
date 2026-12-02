package com.grahambartley.heistcraft.config;

public enum PickingViolation {
  DURATION_BELOW_FLOOR("heistcraft.picking.duration_below_floor"),
  HARDER_METAL_PICKS_FASTER("heistcraft.picking.harder_metal_picks_faster");

  private final String translationKey;

  PickingViolation(final String translationKey) {
    this.translationKey = translationKey;
  }

  public String translationKey() {
    return translationKey;
  }
}
