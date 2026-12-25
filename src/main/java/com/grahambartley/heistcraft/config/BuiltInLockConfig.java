package com.grahambartley.heistcraft.config;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record BuiltInLockConfig(
    boolean builtInLocksEnabled,
    LockMetal vaultDoorMetal,
    LockMetal netheriteDoorMetal,
    LockMetal vaultHatchMetal,
    boolean builtInStartsLocked,
    int vaultDoorSeconds) {

  public static final Setting<Boolean> BUILT_IN_LOCKS_ENABLED =
      Setting.bool("builtInLocksEnabled", true);
  public static final Setting<LockMetal> VAULT_DOOR_METAL =
      Setting.choice("vaultDoorMetal", LockMetal.IRON);
  public static final Setting<LockMetal> NETHERITE_DOOR_METAL =
      Setting.choice("netheriteDoorMetal", LockMetal.NETHERITE);
  public static final Setting<LockMetal> VAULT_HATCH_METAL =
      Setting.choice("vaultHatchMetal", LockMetal.IRON);
  public static final Setting<Boolean> BUILT_IN_STARTS_LOCKED =
      Setting.bool("builtInStartsLocked", false);
  public static final Setting<Integer> VAULT_DOOR_SECONDS =
      Setting.integer("vaultDoorSeconds", 6, 2, 20).unit(SettingUnit.SECONDS);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "builtInLocks",
          BUILT_IN_LOCKS_ENABLED,
          VAULT_DOOR_METAL,
          NETHERITE_DOOR_METAL,
          VAULT_HATCH_METAL,
          BUILT_IN_STARTS_LOCKED,
          VAULT_DOOR_SECONDS);

  public static final BuiltInLockConfig DEFAULT = from(Setting::defaultValue);

  static BuiltInLockConfig from(final SettingReader settings) {
    return new BuiltInLockConfig(
        settings.get(BUILT_IN_LOCKS_ENABLED),
        settings.get(VAULT_DOOR_METAL),
        settings.get(NETHERITE_DOOR_METAL),
        settings.get(VAULT_HATCH_METAL),
        settings.get(BUILT_IN_STARTS_LOCKED),
        settings.get(VAULT_DOOR_SECONDS));
  }
}
