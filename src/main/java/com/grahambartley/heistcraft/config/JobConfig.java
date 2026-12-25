package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record JobConfig(boolean villageChestsOwned, int grudgeFadePerDay) {

  public static final Setting<Boolean> VILLAGE_CHESTS_OWNED =
      Setting.bool("villageChestsOwned", true);
  public static final Setting<Integer> GRUDGE_FADE_PER_DAY =
      Setting.integer("grudgeFadePerDay", 20, 1, 200);

  static final ConfigSection SECTION =
      ConfigSection.world("jobs", VILLAGE_CHESTS_OWNED, GRUDGE_FADE_PER_DAY);

  public static final JobConfig DEFAULT = from(Setting::defaultValue);

  static JobConfig from(final SettingReader settings) {
    return new JobConfig(settings.get(VILLAGE_CHESTS_OWNED), settings.get(GRUDGE_FADE_PER_DAY));
  }
}
