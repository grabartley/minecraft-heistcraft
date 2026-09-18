package com.grahambartley.moredoors.config;

public record LockConfig(
    boolean locksEnabled,
    boolean lockpickingEnabled,
    int keyringCapacity,
    boolean dropLockOnBreak,
    PickDurations pickDurations,
    float pickBreakChance) {

  public static final boolean DEFAULT_LOCKS_ENABLED = true;
  public static final boolean DEFAULT_LOCKPICKING_ENABLED = true;
  public static final int DEFAULT_KEYRING_CAPACITY = 12;
  public static final int SMALLEST_KEYRING_CAPACITY = 1;
  public static final int LARGEST_KEYRING_CAPACITY = 64;
  public static final boolean DEFAULT_DROP_LOCK_ON_BREAK = true;
  public static final float DEFAULT_PICK_BREAK_CHANCE = 0.25f;
  public static final float LOWEST_PICK_BREAK_CHANCE = 0.0f;
  public static final float HIGHEST_PICK_BREAK_CHANCE = 1.0f;

  public static final LockConfig DEFAULT =
      new LockConfig(
          DEFAULT_LOCKS_ENABLED,
          DEFAULT_LOCKPICKING_ENABLED,
          DEFAULT_KEYRING_CAPACITY,
          DEFAULT_DROP_LOCK_ON_BREAK,
          PickDurations.DEFAULT,
          DEFAULT_PICK_BREAK_CHANCE);

  public LockConfig {
    keyringCapacity =
        Math.clamp((long) keyringCapacity, SMALLEST_KEYRING_CAPACITY, LARGEST_KEYRING_CAPACITY);
    pickDurations = (pickDurations == null ? PickDurations.DEFAULT : pickDurations).clamped();
    pickBreakChance =
        Math.clamp(pickBreakChance, LOWEST_PICK_BREAK_CHANCE, HIGHEST_PICK_BREAK_CHANCE);
  }

  public LockConfig withKeyringCapacity(final int capacity) {
    return new LockConfig(
        locksEnabled,
        lockpickingEnabled,
        capacity,
        dropLockOnBreak,
        pickDurations,
        pickBreakChance);
  }

  public LockConfig withLocksEnabled(final boolean enabled) {
    return new LockConfig(
        enabled,
        lockpickingEnabled,
        keyringCapacity,
        dropLockOnBreak,
        pickDurations,
        pickBreakChance);
  }

  public LockConfig withLockpickingEnabled(final boolean enabled) {
    return new LockConfig(
        locksEnabled, enabled, keyringCapacity, dropLockOnBreak, pickDurations, pickBreakChance);
  }

  public LockConfig withDropLockOnBreak(final boolean dropping) {
    return new LockConfig(
        locksEnabled,
        lockpickingEnabled,
        keyringCapacity,
        dropping,
        pickDurations,
        pickBreakChance);
  }

  public LockConfig withPickDurations(final PickDurations durations) {
    return new LockConfig(
        locksEnabled,
        lockpickingEnabled,
        keyringCapacity,
        dropLockOnBreak,
        durations,
        pickBreakChance);
  }

  public LockConfig withPickBreakChance(final float chance) {
    return new LockConfig(
        locksEnabled, lockpickingEnabled, keyringCapacity, dropLockOnBreak, pickDurations, chance);
  }
}
