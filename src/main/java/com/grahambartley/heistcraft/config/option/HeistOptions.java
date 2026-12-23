package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.CrewShares;
import com.grahambartley.heistcraft.config.HeistConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class HeistOptions {

  public static final String SECTION = "heists";
  public static final String CREW_MAX_SIZE = OptionIds.of(SECTION, "crewMaxSize");
  public static final String SUSPICION_GAIN = OptionIds.of(SECTION, "suspicionGain");
  public static final String NOTICE_SPEED = OptionIds.of(SECTION, "noticeSpeed");
  public static final String AWARENESS_INDICATORS = OptionIds.of(SECTION, "awarenessIndicators");
  public static final String MARK_SECONDS = OptionIds.of(SECTION, "markSeconds");
  public static final String INTERIOR_REROLL_ENABLED =
      OptionIds.of(SECTION, "interiorRerollEnabled");
  public static final String PLAN_BONUS = OptionIds.of(SECTION, "planBonus");
  public static final String DOWNED_ENABLED = OptionIds.of(SECTION, "downedEnabled");

  private static final String CREW_SHARE_SEGMENT = "crewShareScale";

  private static final List<ConfigOption<HeistCraftConfig>> SINGLE_OPTIONS =
      List.of(
          new IntOption<>(
              CREW_MAX_SIZE,
              HeistConfig.LOWEST_CREW_MAX_SIZE,
              HeistConfig.HIGHEST_CREW_MAX_SIZE,
              config -> config.heists().crewMaxSize(),
              (config, value) ->
                  ConfigChange.accepted(config.withHeists(config.heists().withCrewMaxSize(value)))),
          new IntOption<>(
              SUSPICION_GAIN,
              HeistConfig.LOWEST_SUSPICION_GAIN,
              HeistConfig.HIGHEST_SUSPICION_GAIN,
              config -> config.heists().suspicionGain(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withHeists(config.heists().withSuspicionGain(value)))),
          new IntOption<>(
              NOTICE_SPEED,
              HeistConfig.LOWEST_NOTICE_SPEED,
              HeistConfig.HIGHEST_NOTICE_SPEED,
              config -> config.heists().noticeSpeed(),
              (config, value) ->
                  ConfigChange.accepted(config.withHeists(config.heists().withNoticeSpeed(value)))),
          new BooleanOption<>(
              AWARENESS_INDICATORS,
              config -> config.heists().awarenessIndicators(),
              (config, value) -> config.withHeists(config.heists().withAwarenessIndicators(value))),
          new IntOption<>(
              MARK_SECONDS,
              HeistConfig.LOWEST_MARK_SECONDS,
              HeistConfig.HIGHEST_MARK_SECONDS,
              config -> config.heists().markSeconds(),
              (config, value) ->
                  ConfigChange.accepted(config.withHeists(config.heists().withMarkSeconds(value)))),
          new BooleanOption<>(
              INTERIOR_REROLL_ENABLED,
              config -> config.heists().interiorRerollEnabled(),
              (config, value) ->
                  config.withHeists(config.heists().withInteriorRerollEnabled(value))),
          new IntOption<>(
              PLAN_BONUS,
              HeistConfig.LOWEST_PLAN_BONUS,
              HeistConfig.HIGHEST_PLAN_BONUS,
              config -> config.heists().planBonus(),
              (config, value) ->
                  ConfigChange.accepted(config.withHeists(config.heists().withPlanBonus(value)))),
          new BooleanOption<>(
              DOWNED_ENABLED,
              config -> config.heists().downedEnabled(),
              (config, value) -> config.withHeists(config.heists().withDownedEnabled(value))));

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      Stream.concat(
              SINGLE_OPTIONS.stream(),
              CrewShares.listedSizes().stream().map(HeistOptions::crewShare))
          .toList();

  private static final ConfigSection<HeistCraftConfig> HEISTS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private HeistOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return HEISTS_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }

  public static String crewShareIdOf(final int crewSize) {
    return OptionIds.of(SECTION, CREW_SHARE_SEGMENT, Integer.toString(crewSize));
  }

  private static ConfigOption<HeistCraftConfig> crewShare(final int crewSize) {
    return new IntOption<>(
        crewShareIdOf(crewSize),
        CrewShares.LOWEST,
        CrewShares.HIGHEST,
        config -> config.heists().crewShares().percentFor(crewSize),
        (config, value) ->
            ConfigChange.unless(
                Optional.of(CrewShares.RISING_KEY)
                    .filter(key -> config.heists().crewShares().risesWith(crewSize, value)),
                () ->
                    config.withHeists(
                        config
                            .heists()
                            .withCrewShares(config.heists().crewShares().with(crewSize, value)))));
  }
}
