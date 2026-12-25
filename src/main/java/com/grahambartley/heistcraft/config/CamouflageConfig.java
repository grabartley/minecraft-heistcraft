package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record CamouflageConfig(boolean hidesLock, boolean pickByHand, boolean copiesTinted) {

  public static final Setting<Boolean> HIDES_LOCK = Setting.bool("camouflageHidesLock", true);
  public static final Setting<Boolean> PICK_BY_HAND = Setting.bool("camouflagePickByHand", true);
  public static final Setting<Boolean> COPIES_TINTED = Setting.bool("camouflageCopiesTinted", true);

  static final ConfigSection SECTION =
      ConfigSection.world("camouflage", HIDES_LOCK, PICK_BY_HAND, COPIES_TINTED);

  public static final CamouflageConfig DEFAULT = from(Setting::defaultValue);

  static CamouflageConfig from(final SettingReader settings) {
    return new CamouflageConfig(
        settings.get(HIDES_LOCK), settings.get(PICK_BY_HAND), settings.get(COPIES_TINTED));
  }
}
