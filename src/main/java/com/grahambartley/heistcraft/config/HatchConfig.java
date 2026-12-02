package com.grahambartley.heistcraft.config;

import java.util.Optional;

public record HatchConfig(
    int minHatchSize, int maxHatchSize, boolean splitWideHatches, boolean trapdoorLocksEnabled) {

  public static final int LOWEST_HATCH_SIZE = 1;
  public static final int DEFAULT_MIN_HATCH_SIZE = LOWEST_HATCH_SIZE;
  public static final int DEFAULT_MAX_HATCH_SIZE = 5;
  public static final boolean DEFAULT_SPLIT_WIDE_HATCHES = true;
  public static final boolean DEFAULT_TRAPDOOR_LOCKS_ENABLED = true;

  public static final HatchConfig DEFAULT =
      new HatchConfig(
          DEFAULT_MIN_HATCH_SIZE,
          DEFAULT_MAX_HATCH_SIZE,
          DEFAULT_SPLIT_WIDE_HATCHES,
          DEFAULT_TRAPDOOR_LOCKS_ENABLED);

  public HatchConfig {
    maxHatchSize = Math.max(maxHatchSize, LOWEST_HATCH_SIZE);
    minHatchSize = Math.clamp(minHatchSize, LOWEST_HATCH_SIZE, maxHatchSize);
  }

  public static Optional<BoundsViolation> violationOf(final int min, final int max) {
    return min > max ? Optional.of(BoundsViolation.MIN_HATCH_ABOVE_MAX_HATCH) : Optional.empty();
  }

  public HatchConfig withMinHatchSize(final int updated) {
    return new HatchConfig(updated, maxHatchSize, splitWideHatches, trapdoorLocksEnabled);
  }

  public HatchConfig withMaxHatchSize(final int updated) {
    return new HatchConfig(minHatchSize, updated, splitWideHatches, trapdoorLocksEnabled);
  }

  public HatchConfig withSplitWideHatches(final boolean updated) {
    return new HatchConfig(minHatchSize, maxHatchSize, updated, trapdoorLocksEnabled);
  }

  public HatchConfig withTrapdoorLocksEnabled(final boolean updated) {
    return new HatchConfig(minHatchSize, maxHatchSize, splitWideHatches, updated);
  }
}
