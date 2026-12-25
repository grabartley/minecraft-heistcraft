package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record AutomaticDoorConfig(boolean enabled, int detectionDistance) {

  public static final Setting<Boolean> ENABLED = Setting.bool("automaticOpeningEnabled", true);
  public static final Setting<Integer> DETECTION_DISTANCE =
      Setting.integer("automaticDetectionDistance", 3, 1, 8).unit(SettingUnit.BLOCKS);

  static AutomaticDoorConfig from(final SettingReader settings) {
    return new AutomaticDoorConfig(settings.get(ENABLED), settings.get(DETECTION_DISTANCE));
  }
}
