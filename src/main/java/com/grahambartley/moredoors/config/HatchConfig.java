package com.grahambartley.moredoors.config;

public record HatchConfig(boolean trapdoorLocksEnabled) {

  public static final boolean DEFAULT_TRAPDOOR_LOCKS_ENABLED = true;

  public static final HatchConfig DEFAULT = new HatchConfig(DEFAULT_TRAPDOOR_LOCKS_ENABLED);

  public HatchConfig withTrapdoorLocksEnabled(final boolean updated) {
    return new HatchConfig(updated);
  }
}
