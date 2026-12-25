package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record LockConfig(
    boolean locksEnabled,
    boolean lockpickingEnabled,
    int keyringCapacity,
    boolean dropLockOnBreak,
    PickingConfig picking) {

  public static final Setting<Boolean> LOCKS_ENABLED = Setting.bool("locksEnabled", true);
  public static final Setting<Boolean> LOCKPICKING_ENABLED =
      Setting.bool("lockpickingEnabled", true);
  public static final Setting<Integer> KEYRING_CAPACITY =
      Setting.integer("keyringCapacity", 12, 1, 64);
  public static final Setting<Boolean> DROP_LOCK_ON_BREAK = Setting.bool("dropLockOnBreak", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "locks",
          LOCKS_ENABLED,
          LOCKPICKING_ENABLED,
          KEYRING_CAPACITY,
          DROP_LOCK_ON_BREAK,
          PickDurations.GOLD,
          PickDurations.COPPER,
          PickDurations.IRON,
          PickDurations.DIAMOND,
          PickingConfig.MINIGAME_ENABLED);

  public static final LockConfig DEFAULT = from(Setting::defaultValue);

  static LockConfig from(final SettingReader settings) {
    return new LockConfig(
        settings.get(LOCKS_ENABLED),
        settings.get(LOCKPICKING_ENABLED),
        settings.get(KEYRING_CAPACITY),
        settings.get(DROP_LOCK_ON_BREAK),
        PickingConfig.from(settings));
  }

  public LockConfig alwaysOn() {
    return new LockConfig(true, true, keyringCapacity, dropLockOnBreak, picking);
  }

  public LockConfig switchedOff() {
    return new LockConfig(false, lockpickingEnabled, keyringCapacity, dropLockOnBreak, picking);
  }
}
