package com.grahambartley.moredoors.config;

public record LockConfig(boolean locksEnabled, boolean lockpickingEnabled) {

  public static final boolean DEFAULT_LOCKS_ENABLED = true;
  public static final boolean DEFAULT_LOCKPICKING_ENABLED = true;

  public static final LockConfig DEFAULT =
      new LockConfig(DEFAULT_LOCKS_ENABLED, DEFAULT_LOCKPICKING_ENABLED);
}
