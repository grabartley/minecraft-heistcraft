package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class AlarmOptions {

  public static final String SECTION = "alarms";
  public static final String ALARMS_ENABLED = OptionIds.of(SECTION, "alarmsEnabled");
  public static final String ALARM_RADIUS = OptionIds.of(SECTION, "alarmRadius");
  public static final String ALARM_VOLUME = OptionIds.of(SECTION, "alarmVolume");
  public static final String ALARM_COOLDOWN_TICKS = OptionIds.of(SECTION, "alarmCooldownTicks");
  public static final String ALARM_DOORBELL_RADIUS = OptionIds.of(SECTION, "alarmDoorbellRadius");
  public static final String ALARM_ON_GIVE_UP = OptionIds.of(SECTION, "alarmOnGiveUp");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              ALARMS_ENABLED,
              config -> config.alarms().alarmsEnabled(),
              (config, value) -> config.withAlarms(config.alarms().withAlarmsEnabled(value))),
          new IntOption<>(
              ALARM_RADIUS,
              AlarmConfig.LOWEST_ALARM_RADIUS,
              AlarmConfig.HIGHEST_ALARM_RADIUS,
              config -> config.alarms().alarmRadius(),
              (config, value) ->
                  ConfigChange.accepted(config.withAlarms(config.alarms().withAlarmRadius(value)))),
          new IntOption<>(
              ALARM_VOLUME,
              AlarmConfig.LOWEST_ALARM_VOLUME,
              AlarmConfig.HIGHEST_ALARM_VOLUME,
              config -> config.alarms().alarmVolume(),
              (config, value) ->
                  ConfigChange.accepted(config.withAlarms(config.alarms().withAlarmVolume(value)))),
          new IntOption<>(
              ALARM_COOLDOWN_TICKS,
              AlarmConfig.LOWEST_ALARM_COOLDOWN_TICKS,
              AlarmConfig.HIGHEST_ALARM_COOLDOWN_TICKS,
              config -> config.alarms().alarmCooldownTicks(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withAlarms(config.alarms().withAlarmCooldownTicks(value)))),
          new IntOption<>(
              ALARM_DOORBELL_RADIUS,
              AlarmConfig.LOWEST_ALARM_DOORBELL_RADIUS,
              AlarmConfig.HIGHEST_ALARM_DOORBELL_RADIUS,
              config -> config.alarms().alarmDoorbellRadius(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withAlarms(config.alarms().withAlarmDoorbellRadius(value)))),
          new BooleanOption<>(
              ALARM_ON_GIVE_UP,
              config -> config.alarms().alarmOnGiveUp(),
              (config, value) -> config.withAlarms(config.alarms().withAlarmOnGiveUp(value))));

  private static final ConfigSection<HeistCraftConfig> ALARMS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private AlarmOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return ALARMS_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
