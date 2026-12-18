package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.Optional;
import net.minecraft.block.BlockState;

public enum PryTarget {
  SEWER_GRATE(80),
  SUPPLY_CRATE(20);

  private final int ticks;

  PryTarget(final int ticks) {
    this.ticks = ticks;
  }

  public int ticks() {
    return ticks;
  }

  public static Optional<PryTarget> of(final BlockState state) {
    return of(state.isIn(GearTags.CROWBAR_SLOW), state.isIn(GearTags.CROWBAR_QUICK));
  }

  static Optional<PryTarget> of(final boolean grate, final boolean crate) {
    if (grate) {
      return Optional.of(SEWER_GRATE);
    }
    return crate ? Optional.of(SUPPLY_CRATE) : Optional.empty();
  }
}
