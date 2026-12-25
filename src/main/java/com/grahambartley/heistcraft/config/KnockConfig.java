package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.Setting;

public record KnockConfig(boolean enabled, int radius, int volume) {

  public static final Setting<Boolean> ENABLED = Setting.bool("knockingEnabled", true);
  public static final Setting<Integer> RADIUS = SoundReach.radius("knockRadius", 16);
  public static final Setting<Integer> VOLUME = SoundReach.volume("knockVolume", 100);

  static KnockConfig from(final SettingReader settings) {
    return new KnockConfig(settings.get(ENABLED), settings.get(RADIUS), settings.get(VOLUME));
  }
}
