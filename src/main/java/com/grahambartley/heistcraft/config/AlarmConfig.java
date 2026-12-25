package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record AlarmConfig(
    boolean alarmsEnabled,
    int alarmRadius,
    int alarmVolume,
    int alarmCooldownTicks,
    int alarmDoorbellRadius,
    boolean alarmOnGiveUp) {

  public static final Setting<Boolean> ALARMS_ENABLED = Setting.bool("alarmsEnabled", true);
  public static final Setting<Integer> ALARM_RADIUS =
      Setting.integer("alarmRadius", 32, 1, 64).unit(SettingUnit.BLOCKS);
  public static final Setting<Integer> ALARM_VOLUME =
      Setting.integer("alarmVolume", 100, 1, 100).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> ALARM_COOLDOWN_TICKS =
      Setting.integer("alarmCooldownTicks", 200, 20, 6000).unit(SettingUnit.TICKS);
  public static final Setting<Integer> ALARM_DOORBELL_RADIUS =
      Setting.integer("alarmDoorbellRadius", 8, 0, 32).unit(SettingUnit.BLOCKS);
  public static final Setting<Boolean> ALARM_ON_GIVE_UP = Setting.bool("alarmOnGiveUp", true);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "alarms",
          ALARMS_ENABLED,
          ALARM_RADIUS,
          ALARM_VOLUME,
          ALARM_COOLDOWN_TICKS,
          ALARM_DOORBELL_RADIUS,
          ALARM_ON_GIVE_UP);

  public static final AlarmConfig DEFAULT = from(Setting::defaultValue);

  static AlarmConfig from(final SettingReader settings) {
    return new AlarmConfig(
        settings.get(ALARMS_ENABLED),
        settings.get(ALARM_RADIUS),
        settings.get(ALARM_VOLUME),
        settings.get(ALARM_COOLDOWN_TICKS),
        settings.get(ALARM_DOORBELL_RADIUS),
        settings.get(ALARM_ON_GIVE_UP));
  }
}
