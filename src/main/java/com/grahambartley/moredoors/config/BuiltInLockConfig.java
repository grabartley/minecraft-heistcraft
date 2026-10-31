package com.grahambartley.moredoors.config;

import com.grahambartley.moredoors.lock.LockMetal;

public record BuiltInLockConfig(
    boolean builtInLocksEnabled,
    LockMetal vaultDoorMetal,
    LockMetal netheriteDoorMetal,
    LockMetal vaultHatchMetal,
    boolean builtInStartsLocked) {

  public static final boolean DEFAULT_BUILT_IN_LOCKS_ENABLED = true;
  public static final LockMetal DEFAULT_VAULT_DOOR_METAL = LockMetal.IRON;
  public static final LockMetal DEFAULT_NETHERITE_DOOR_METAL = LockMetal.NETHERITE;
  public static final LockMetal DEFAULT_VAULT_HATCH_METAL = LockMetal.IRON;
  public static final boolean DEFAULT_BUILT_IN_STARTS_LOCKED = false;

  public static final BuiltInLockConfig DEFAULT =
      new BuiltInLockConfig(
          DEFAULT_BUILT_IN_LOCKS_ENABLED,
          DEFAULT_VAULT_DOOR_METAL,
          DEFAULT_NETHERITE_DOOR_METAL,
          DEFAULT_VAULT_HATCH_METAL,
          DEFAULT_BUILT_IN_STARTS_LOCKED);

  public BuiltInLockConfig withBuiltInLocksEnabled(final boolean updated) {
    return new BuiltInLockConfig(
        updated, vaultDoorMetal, netheriteDoorMetal, vaultHatchMetal, builtInStartsLocked);
  }

  public BuiltInLockConfig withVaultDoorMetal(final LockMetal updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled, updated, netheriteDoorMetal, vaultHatchMetal, builtInStartsLocked);
  }

  public BuiltInLockConfig withNetheriteDoorMetal(final LockMetal updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled, vaultDoorMetal, updated, vaultHatchMetal, builtInStartsLocked);
  }

  public BuiltInLockConfig withVaultHatchMetal(final LockMetal updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled, vaultDoorMetal, netheriteDoorMetal, updated, builtInStartsLocked);
  }

  public BuiltInLockConfig withBuiltInStartsLocked(final boolean updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled, vaultDoorMetal, netheriteDoorMetal, vaultHatchMetal, updated);
  }
}
