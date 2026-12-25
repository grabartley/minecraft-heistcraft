package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record KnockingConfig(KnockConfig knocks, DoorbellConfig doorbells) {

  static final ConfigSection SECTION =
      ConfigSection.world(
          "knocking",
          KnockConfig.ENABLED,
          KnockConfig.RADIUS,
          KnockConfig.VOLUME,
          DoorbellConfig.ENABLED,
          DoorbellConfig.RADIUS,
          DoorbellConfig.VOLUME,
          DoorbellConfig.COOLDOWN);

  public static final KnockingConfig DEFAULT = from(Setting::defaultValue);

  static KnockingConfig from(final SettingReader settings) {
    return new KnockingConfig(KnockConfig.from(settings), DoorbellConfig.from(settings));
  }
}
