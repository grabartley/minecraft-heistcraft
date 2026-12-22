package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.WantedConfig;
import java.util.List;

public final class WantedOptions {

  public static final String SECTION = "wanted";
  public static final String WANTED_ENABLED = OptionIds.of(SECTION, "wantedEnabled");
  public static final String BOUNTY_PARTIES_ENABLED = OptionIds.of(SECTION, "bountyPartiesEnabled");
  public static final String WANTED_DECAY_DAYS = OptionIds.of(SECTION, "wantedDecayDays");
  public static final String BOUNTY_INTERVAL_MINUTES =
      OptionIds.of(SECTION, "bountyIntervalMinutes");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              WANTED_ENABLED,
              config -> config.wanted().wantedEnabled(),
              (config, value) -> config.withWanted(config.wanted().withWantedEnabled(value))),
          new BooleanOption<>(
              BOUNTY_PARTIES_ENABLED,
              config -> config.wanted().bountyPartiesEnabled(),
              (config, value) ->
                  config.withWanted(config.wanted().withBountyPartiesEnabled(value))),
          new IntOption<>(
              WANTED_DECAY_DAYS,
              WantedConfig.FEWEST_WANTED_DECAY_DAYS,
              WantedConfig.MOST_WANTED_DECAY_DAYS,
              config -> config.wanted().wantedDecayDays(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withWanted(config.wanted().withWantedDecayDays(value)))),
          new IntOption<>(
              BOUNTY_INTERVAL_MINUTES,
              WantedConfig.FEWEST_BOUNTY_INTERVAL_MINUTES,
              WantedConfig.MOST_BOUNTY_INTERVAL_MINUTES,
              config -> config.wanted().bountyIntervalMinutes(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withWanted(config.wanted().withBountyIntervalMinutes(value)))));

  private static final ConfigSection<HeistCraftConfig> WANTED_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private WantedOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return WANTED_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
