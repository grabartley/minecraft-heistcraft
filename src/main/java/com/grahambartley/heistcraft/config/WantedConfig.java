package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record WantedConfig(
    boolean wantedEnabled,
    boolean bountyPartiesEnabled,
    int wantedDecayDays,
    int bountyIntervalMinutes) {

  public static final Setting<Boolean> WANTED_ENABLED = Setting.bool("wantedEnabled", true);
  public static final Setting<Boolean> BOUNTY_PARTIES_ENABLED =
      Setting.bool("bountyPartiesEnabled", true);
  public static final Setting<Integer> WANTED_DECAY_DAYS =
      Setting.integer("wantedDecayDays", 2, 1, 30).unit(SettingUnit.DAYS);
  public static final Setting<Integer> BOUNTY_INTERVAL_MINUTES =
      Setting.integer("bountyIntervalMinutes", 20, 5, 120).unit(SettingUnit.MINUTES);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "wanted",
          WANTED_ENABLED,
          BOUNTY_PARTIES_ENABLED,
          WANTED_DECAY_DAYS,
          BOUNTY_INTERVAL_MINUTES);

  public static final WantedConfig DEFAULT = from(Setting::defaultValue);

  static WantedConfig from(final SettingReader settings) {
    return new WantedConfig(
        settings.get(WANTED_ENABLED),
        settings.get(BOUNTY_PARTIES_ENABLED),
        settings.get(WANTED_DECAY_DAYS),
        settings.get(BOUNTY_INTERVAL_MINUTES));
  }

  public boolean sendsBountyParties() {
    return wantedEnabled && bountyPartiesEnabled;
  }
}
