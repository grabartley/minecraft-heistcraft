package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record LocksmithConfig(
    boolean locksmithEnabled,
    boolean locksmithShopsEnabled,
    boolean keyCopyEnabled,
    int keyCopyEmeralds) {

  public static final Setting<Boolean> LOCKSMITH_ENABLED = Setting.bool("locksmithEnabled", true);
  public static final Setting<Boolean> LOCKSMITH_SHOPS_ENABLED =
      Setting.bool("locksmithShopsEnabled", true);
  public static final Setting<Boolean> KEY_COPY_ENABLED = Setting.bool("keyCopyEnabled", true);
  public static final Setting<Integer> KEY_COPY_EMERALDS =
      Setting.integer("keyCopyEmeralds", 1, 1, 16);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "locksmith",
          LOCKSMITH_ENABLED,
          LOCKSMITH_SHOPS_ENABLED,
          KEY_COPY_ENABLED,
          KEY_COPY_EMERALDS);

  public static final LocksmithConfig DEFAULT = from(Setting::defaultValue);

  static LocksmithConfig from(final SettingReader settings) {
    return new LocksmithConfig(
        settings.get(LOCKSMITH_ENABLED),
        settings.get(LOCKSMITH_SHOPS_ENABLED),
        settings.get(KEY_COPY_ENABLED),
        settings.get(KEY_COPY_EMERALDS));
  }
}
