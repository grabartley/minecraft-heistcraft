package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record GoreConfig(boolean dismembermentEnabled, boolean playersCanBeMaimed) {

  public static final Setting<Boolean> DISMEMBERMENT_ENABLED =
      Setting.bool("dismembermentEnabled", true);
  public static final Setting<Boolean> PLAYERS_CAN_BE_MAIMED =
      Setting.bool("playersCanBeMaimed", true);

  static final ConfigSection SECTION =
      ConfigSection.world("gore", DISMEMBERMENT_ENABLED, PLAYERS_CAN_BE_MAIMED);

  public static final GoreConfig DEFAULT = from(Setting::defaultValue);

  static GoreConfig from(final SettingReader settings) {
    return new GoreConfig(settings.get(DISMEMBERMENT_ENABLED), settings.get(PLAYERS_CAN_BE_MAIMED));
  }

  public boolean allowsLostParts(final boolean player) {
    return dismembermentEnabled && (!player || playersCanBeMaimed);
  }
}
