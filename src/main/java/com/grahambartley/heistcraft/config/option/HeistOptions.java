package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class HeistOptions {

  public static final String SECTION = "heists";
  public static final String CREW_MAX_SIZE = OptionIds.of(SECTION, "crewMaxSize");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new IntOption<>(
              CREW_MAX_SIZE,
              HeistConfig.LOWEST_CREW_MAX_SIZE,
              HeistConfig.HIGHEST_CREW_MAX_SIZE,
              config -> config.heists().crewMaxSize(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withHeists(config.heists().withCrewMaxSize(value)))));

  private static final ConfigSection<HeistCraftConfig> HEISTS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private HeistOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return HEISTS_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
