package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public final class PlayerSettings {

  public static final Setting<Boolean> SHOW_SETTINGS_HINT = Setting.bool("showSettingsHint", true);
  public static final Setting<Boolean> SIREN_LIGHTS = Setting.bool("sirenLights", true);
  public static final Setting<Boolean> HEAT_HUD = Setting.bool("heatHud", true);

  static final ConfigSection SECTION =
      ConfigSection.client("client", SHOW_SETTINGS_HINT, SIREN_LIGHTS, HEAT_HUD).jsonKey("");

  private PlayerSettings() {}
}
