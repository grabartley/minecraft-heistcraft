package com.grahambartley.heistcraft.config;

public record FenceConfig(
    boolean fenceEnabled, int hideoutChance, int fencePriceScale, boolean stolenOnly) {

  public static final boolean DEFAULT_FENCE_ENABLED = true;
  public static final int DEFAULT_HIDEOUT_CHANCE = 33;
  public static final int LOWEST_HIDEOUT_CHANCE = 0;
  public static final int HIGHEST_HIDEOUT_CHANCE = 100;
  public static final int DEFAULT_FENCE_PRICE_SCALE = 100;
  public static final int LOWEST_FENCE_PRICE_SCALE = 25;
  public static final int HIGHEST_FENCE_PRICE_SCALE = 400;
  public static final boolean DEFAULT_STOLEN_ONLY = true;

  public static final FenceConfig DEFAULT =
      new FenceConfig(
          DEFAULT_FENCE_ENABLED,
          DEFAULT_HIDEOUT_CHANCE,
          DEFAULT_FENCE_PRICE_SCALE,
          DEFAULT_STOLEN_ONLY);

  public FenceConfig {
    hideoutChance = Math.clamp(hideoutChance, LOWEST_HIDEOUT_CHANCE, HIGHEST_HIDEOUT_CHANCE);
    fencePriceScale =
        Math.clamp(fencePriceScale, LOWEST_FENCE_PRICE_SCALE, HIGHEST_FENCE_PRICE_SCALE);
  }

  public boolean refusesStolenElsewhere() {
    return fenceEnabled && stolenOnly;
  }

  public FenceConfig withFenceEnabled(final boolean updated) {
    return new FenceConfig(updated, hideoutChance, fencePriceScale, stolenOnly);
  }

  public FenceConfig withHideoutChance(final int updated) {
    return new FenceConfig(fenceEnabled, updated, fencePriceScale, stolenOnly);
  }

  public FenceConfig withFencePriceScale(final int updated) {
    return new FenceConfig(fenceEnabled, hideoutChance, updated, stolenOnly);
  }

  public FenceConfig withStolenOnly(final boolean updated) {
    return new FenceConfig(fenceEnabled, hideoutChance, fencePriceScale, updated);
  }
}
