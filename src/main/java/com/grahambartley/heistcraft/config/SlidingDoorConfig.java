package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record SlidingDoorConfig(boolean slidingDoorsEnabled, AutomaticDoorConfig automatic) {

  public static final Setting<Boolean> SLIDING_DOORS_ENABLED =
      Setting.bool("slidingDoorsEnabled", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
              "sliding",
              SLIDING_DOORS_ENABLED,
              AutomaticDoorConfig.ENABLED,
              AutomaticDoorConfig.DETECTION_DISTANCE)
          .jsonKey("slidingDoors");

  public static final SlidingDoorConfig DEFAULT = from(Setting::defaultValue);

  static SlidingDoorConfig from(final SettingReader settings) {
    return new SlidingDoorConfig(
        settings.get(SLIDING_DOORS_ENABLED), AutomaticDoorConfig.from(settings));
  }

  public boolean opensAutomaticDoorsOnApproach() {
    return slidingDoorsEnabled && automatic.enabled();
  }
}
