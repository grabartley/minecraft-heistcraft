package com.grahambartley.heistcraft.config;

public record AlarmConfig(
    boolean alarmsEnabled,
    int alarmRadius,
    int alarmVolume,
    int alarmCooldownTicks,
    int alarmDoorbellRadius,
    boolean alarmOnGiveUp) {

  public static final boolean DEFAULT_ALARMS_ENABLED = true;
  public static final int DEFAULT_ALARM_RADIUS = 32;
  public static final int DEFAULT_ALARM_VOLUME = 100;
  public static final int DEFAULT_ALARM_COOLDOWN_TICKS = 200;
  public static final int DEFAULT_ALARM_DOORBELL_RADIUS = 8;
  public static final boolean DEFAULT_ALARM_ON_GIVE_UP = true;
  public static final int LOWEST_ALARM_RADIUS = 1;
  public static final int HIGHEST_ALARM_RADIUS = 64;
  public static final int LOWEST_ALARM_VOLUME = 1;
  public static final int HIGHEST_ALARM_VOLUME = 100;
  public static final int LOWEST_ALARM_COOLDOWN_TICKS = 20;
  public static final int HIGHEST_ALARM_COOLDOWN_TICKS = 6000;
  public static final int LOWEST_ALARM_DOORBELL_RADIUS = 0;
  public static final int HIGHEST_ALARM_DOORBELL_RADIUS = 32;

  public static final AlarmConfig DEFAULT =
      new AlarmConfig(
          DEFAULT_ALARMS_ENABLED,
          DEFAULT_ALARM_RADIUS,
          DEFAULT_ALARM_VOLUME,
          DEFAULT_ALARM_COOLDOWN_TICKS,
          DEFAULT_ALARM_DOORBELL_RADIUS,
          DEFAULT_ALARM_ON_GIVE_UP);

  public AlarmConfig {
    alarmRadius = Math.clamp(alarmRadius, LOWEST_ALARM_RADIUS, HIGHEST_ALARM_RADIUS);
    alarmVolume = Math.clamp(alarmVolume, LOWEST_ALARM_VOLUME, HIGHEST_ALARM_VOLUME);
    alarmCooldownTicks =
        Math.clamp(alarmCooldownTicks, LOWEST_ALARM_COOLDOWN_TICKS, HIGHEST_ALARM_COOLDOWN_TICKS);
    alarmDoorbellRadius =
        Math.clamp(
            alarmDoorbellRadius, LOWEST_ALARM_DOORBELL_RADIUS, HIGHEST_ALARM_DOORBELL_RADIUS);
  }

  public AlarmConfig withAlarmsEnabled(final boolean updated) {
    return new AlarmConfig(
        updated, alarmRadius, alarmVolume, alarmCooldownTicks, alarmDoorbellRadius, alarmOnGiveUp);
  }

  public AlarmConfig withAlarmRadius(final int updated) {
    return new AlarmConfig(
        alarmsEnabled,
        updated,
        alarmVolume,
        alarmCooldownTicks,
        alarmDoorbellRadius,
        alarmOnGiveUp);
  }

  public AlarmConfig withAlarmVolume(final int updated) {
    return new AlarmConfig(
        alarmsEnabled,
        alarmRadius,
        updated,
        alarmCooldownTicks,
        alarmDoorbellRadius,
        alarmOnGiveUp);
  }

  public AlarmConfig withAlarmCooldownTicks(final int updated) {
    return new AlarmConfig(
        alarmsEnabled, alarmRadius, alarmVolume, updated, alarmDoorbellRadius, alarmOnGiveUp);
  }

  public AlarmConfig withAlarmDoorbellRadius(final int updated) {
    return new AlarmConfig(
        alarmsEnabled, alarmRadius, alarmVolume, alarmCooldownTicks, updated, alarmOnGiveUp);
  }

  public AlarmConfig withAlarmOnGiveUp(final boolean updated) {
    return new AlarmConfig(
        alarmsEnabled, alarmRadius, alarmVolume, alarmCooldownTicks, alarmDoorbellRadius, updated);
  }
}
