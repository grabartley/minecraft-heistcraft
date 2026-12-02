package com.grahambartley.heistcraft.config;

import java.util.Optional;

public record PickDurations(int goldTicks, int copperTicks, int ironTicks, int diamondTicks) {

  public static final int FEWEST_TICKS = 1;

  public static final PickDurations DEFAULT =
      new PickDurations(
          PickTier.GOLD.defaultTicks(),
          PickTier.COPPER.defaultTicks(),
          PickTier.IRON.defaultTicks(),
          PickTier.DIAMOND.defaultTicks());

  public int ticksFor(final PickTier tier) {
    return tier.readFrom(this);
  }

  public PickDurations clamped() {
    PickDurations adopted = this;
    int softest = FEWEST_TICKS;
    for (final PickTier tier : PickTier.values()) {
      softest = Math.max(tier.readFrom(adopted), softest);
      adopted = tier.setOn(adopted, softest);
    }
    return adopted;
  }

  public Optional<PickingViolation> violation() {
    int softest = Integer.MIN_VALUE;
    for (final PickTier tier : PickTier.values()) {
      final int ticks = tier.readFrom(this);
      if (ticks < FEWEST_TICKS) {
        return Optional.of(PickingViolation.DURATION_BELOW_FLOOR);
      }
      if (ticks < softest) {
        return Optional.of(PickingViolation.HARDER_METAL_PICKS_FASTER);
      }
      softest = ticks;
    }
    return Optional.empty();
  }
}
