package com.grahambartley.moredoors.config;

public record KnockingConfig(boolean knockingEnabled, boolean doorbellsEnabled) {

  public static final boolean DEFAULT_KNOCKING_ENABLED = true;
  public static final boolean DEFAULT_DOORBELLS_ENABLED = true;

  public static final KnockingConfig DEFAULT =
      new KnockingConfig(DEFAULT_KNOCKING_ENABLED, DEFAULT_DOORBELLS_ENABLED);
}
