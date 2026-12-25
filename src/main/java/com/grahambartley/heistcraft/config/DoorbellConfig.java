package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record DoorbellConfig(boolean enabled, int radius, int volume, int cooldownTicks) {

  public static final Setting<Boolean> ENABLED = Setting.bool("doorbellsEnabled", true);
  public static final Setting<Integer> RADIUS = SoundReach.radius("doorbellRadius", 24);
  public static final Setting<Integer> VOLUME = SoundReach.volume("doorbellVolume", 80);
  public static final Setting<Integer> COOLDOWN =
      Setting.integer("doorbellCooldown", 40, 0, 1200).unit(SettingUnit.TICKS);

  static DoorbellConfig from(final SettingReader settings) {
    return new DoorbellConfig(
        settings.get(ENABLED), settings.get(RADIUS), settings.get(VOLUME), settings.get(COOLDOWN));
  }
}
