package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;
import java.util.List;
import java.util.stream.Stream;

public record HeistConfig(
    int crewMaxSize,
    int suspicionGain,
    int noticeSpeed,
    boolean awarenessIndicators,
    int markSeconds,
    boolean interiorRerollEnabled,
    int planBonus,
    CrewShares crewShares,
    boolean downedEnabled) {

  public static final Setting<Integer> CREW_MAX_SIZE = Setting.integer("crewMaxSize", 4, 2, 8);
  public static final Setting<Integer> SUSPICION_GAIN =
      Setting.integer("suspicionGain", 100, 10, 500).unit(SettingUnit.PERCENT);
  public static final Setting<Integer> NOTICE_SPEED =
      Setting.integer("noticeSpeed", 100, 25, 400).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> AWARENESS_INDICATORS =
      Setting.bool("awarenessIndicators", true);
  public static final Setting<Integer> MARK_SECONDS =
      Setting.integer("markSeconds", 60, 10, 600).unit(SettingUnit.SECONDS);
  public static final Setting<Boolean> INTERIOR_REROLL_ENABLED =
      Setting.bool("interiorRerollEnabled", true);
  public static final Setting<Integer> PLAN_BONUS =
      Setting.integer("planBonus", 15, 0, 100).unit(SettingUnit.PERCENT);
  public static final Setting<Boolean> DOWNED_ENABLED = Setting.bool("downedEnabled", true);

  private static final List<Setting<?>> SETTINGS =
      List.of(
          CREW_MAX_SIZE,
          SUSPICION_GAIN,
          NOTICE_SPEED,
          AWARENESS_INDICATORS,
          MARK_SECONDS,
          INTERIOR_REROLL_ENABLED,
          PLAN_BONUS,
          DOWNED_ENABLED);

  static final ConfigSection SECTION =
      ConfigSection.world(
          "heists",
          Stream.concat(SETTINGS.stream(), CrewShares.BY_CREW_SIZE.stream())
              .toArray(Setting<?>[]::new));

  public static final HeistConfig DEFAULT = from(Setting::defaultValue);

  static HeistConfig from(final SettingReader settings) {
    return new HeistConfig(
        settings.get(CREW_MAX_SIZE),
        settings.get(SUSPICION_GAIN),
        settings.get(NOTICE_SPEED),
        settings.get(AWARENESS_INDICATORS),
        settings.get(MARK_SECONDS),
        settings.get(INTERIOR_REROLL_ENABLED),
        settings.get(PLAN_BONUS),
        CrewShares.from(settings),
        settings.get(DOWNED_ENABLED));
  }
}
