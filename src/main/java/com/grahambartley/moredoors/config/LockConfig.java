package com.grahambartley.moredoors.config;

public record LockConfig(boolean locksEnabled, boolean lockpickingEnabled, int keyringCapacity) {

  public static final boolean DEFAULT_LOCKS_ENABLED = true;
  public static final boolean DEFAULT_LOCKPICKING_ENABLED = true;
  public static final int DEFAULT_KEYRING_CAPACITY = 12;
  public static final int SMALLEST_KEYRING_CAPACITY = 1;
  public static final int LARGEST_KEYRING_CAPACITY = 64;

  public static final LockConfig DEFAULT =
      new LockConfig(DEFAULT_LOCKS_ENABLED, DEFAULT_LOCKPICKING_ENABLED, DEFAULT_KEYRING_CAPACITY);

  public LockConfig {
    keyringCapacity =
        Math.clamp((long) keyringCapacity, SMALLEST_KEYRING_CAPACITY, LARGEST_KEYRING_CAPACITY);
  }

  public LockConfig withKeyringCapacity(final int capacity) {
    return new LockConfig(locksEnabled, lockpickingEnabled, capacity);
  }
}
