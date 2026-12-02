package com.grahambartley.heistcraft.config;

import com.grahambartley.heistcraft.lock.LockMetal;

public record BuiltInLockConfig(
    boolean builtInLocksEnabled,
    LockMetal vaultDoorMetal,
    LockMetal netheriteDoorMetal,
    LockMetal vaultHatchMetal,
    boolean builtInStartsLocked,
    int vaultDoorSeconds) {

  public static final boolean DEFAULT_BUILT_IN_LOCKS_ENABLED = true;
  public static final LockMetal DEFAULT_VAULT_DOOR_METAL = LockMetal.IRON;
  public static final LockMetal DEFAULT_NETHERITE_DOOR_METAL = LockMetal.NETHERITE;
  public static final LockMetal DEFAULT_VAULT_HATCH_METAL = LockMetal.IRON;
  public static final boolean DEFAULT_BUILT_IN_STARTS_LOCKED = false;
  public static final int DEFAULT_VAULT_DOOR_SECONDS = 6;
  public static final int LOWEST_VAULT_DOOR_SECONDS = 2;
  public static final int HIGHEST_VAULT_DOOR_SECONDS = 20;

  public static final BuiltInLockConfig DEFAULT =
      new BuiltInLockConfig(
          DEFAULT_BUILT_IN_LOCKS_ENABLED,
          DEFAULT_VAULT_DOOR_METAL,
          DEFAULT_NETHERITE_DOOR_METAL,
          DEFAULT_VAULT_HATCH_METAL,
          DEFAULT_BUILT_IN_STARTS_LOCKED,
          DEFAULT_VAULT_DOOR_SECONDS);

  public BuiltInLockConfig {
    vaultDoorSeconds =
        Math.clamp(vaultDoorSeconds, LOWEST_VAULT_DOOR_SECONDS, HIGHEST_VAULT_DOOR_SECONDS);
  }

  public BuiltInLockConfig withBuiltInLocksEnabled(final boolean updated) {
    return new BuiltInLockConfig(
        updated,
        vaultDoorMetal,
        netheriteDoorMetal,
        vaultHatchMetal,
        builtInStartsLocked,
        vaultDoorSeconds);
  }

  public BuiltInLockConfig withVaultDoorMetal(final LockMetal updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled,
        updated,
        netheriteDoorMetal,
        vaultHatchMetal,
        builtInStartsLocked,
        vaultDoorSeconds);
  }

  public BuiltInLockConfig withNetheriteDoorMetal(final LockMetal updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled,
        vaultDoorMetal,
        updated,
        vaultHatchMetal,
        builtInStartsLocked,
        vaultDoorSeconds);
  }

  public BuiltInLockConfig withVaultHatchMetal(final LockMetal updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled,
        vaultDoorMetal,
        netheriteDoorMetal,
        updated,
        builtInStartsLocked,
        vaultDoorSeconds);
  }

  public BuiltInLockConfig withBuiltInStartsLocked(final boolean updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled,
        vaultDoorMetal,
        netheriteDoorMetal,
        vaultHatchMetal,
        updated,
        vaultDoorSeconds);
  }

  public BuiltInLockConfig withVaultDoorSeconds(final int updated) {
    return new BuiltInLockConfig(
        builtInLocksEnabled,
        vaultDoorMetal,
        netheriteDoorMetal,
        vaultHatchMetal,
        builtInStartsLocked,
        updated);
  }
}
