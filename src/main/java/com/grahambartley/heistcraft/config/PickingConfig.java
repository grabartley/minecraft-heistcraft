package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.Setting;

public record PickingConfig(PickDurations durations, boolean minigameEnabled) {

  public static final Setting<Boolean> MINIGAME_ENABLED = Setting.bool("minigameEnabled", true);

  static PickingConfig from(final SettingReader settings) {
    return new PickingConfig(PickDurations.from(settings), settings.get(MINIGAME_ENABLED));
  }
}
