package com.grahambartley.heistcraft.config;

import java.util.function.UnaryOperator;

public record LockConfig(
    boolean locksEnabled,
    boolean lockpickingEnabled,
    int keyringCapacity,
    boolean dropLockOnBreak,
    PickingConfig picking) {

  public static final boolean DEFAULT_LOCKS_ENABLED = true;
  public static final boolean DEFAULT_LOCKPICKING_ENABLED = true;
  public static final int DEFAULT_KEYRING_CAPACITY = 12;
  public static final int SMALLEST_KEYRING_CAPACITY = 1;
  public static final int LARGEST_KEYRING_CAPACITY = 64;
  public static final boolean DEFAULT_DROP_LOCK_ON_BREAK = true;

  public static final LockConfig DEFAULT =
      new LockConfig(
          DEFAULT_LOCKS_ENABLED,
          DEFAULT_LOCKPICKING_ENABLED,
          DEFAULT_KEYRING_CAPACITY,
          DEFAULT_DROP_LOCK_ON_BREAK,
          PickingConfig.DEFAULT);

  public LockConfig {
    keyringCapacity =
        Math.clamp((long) keyringCapacity, SMALLEST_KEYRING_CAPACITY, LARGEST_KEYRING_CAPACITY);
    picking = picking == null ? PickingConfig.DEFAULT : picking;
  }

  public LockConfig withKeyringCapacity(final int capacity) {
    return new LockConfig(locksEnabled, lockpickingEnabled, capacity, dropLockOnBreak, picking);
  }

  public LockConfig withLocksEnabled(final boolean enabled) {
    return new LockConfig(enabled, lockpickingEnabled, keyringCapacity, dropLockOnBreak, picking);
  }

  public LockConfig withLockpickingEnabled(final boolean enabled) {
    return new LockConfig(locksEnabled, enabled, keyringCapacity, dropLockOnBreak, picking);
  }

  public LockConfig withDropLockOnBreak(final boolean dropping) {
    return new LockConfig(locksEnabled, lockpickingEnabled, keyringCapacity, dropping, picking);
  }

  public LockConfig withPicking(final UnaryOperator<PickingConfig> change) {
    return withPicking(change.apply(picking));
  }

  public LockConfig withPicking(final PickingConfig replacement) {
    return new LockConfig(
        locksEnabled, lockpickingEnabled, keyringCapacity, dropLockOnBreak, replacement);
  }
}
