package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.JobConfig;
import java.util.List;

public final class JobOptions {

  public static final String SECTION = "jobs";
  public static final String VILLAGE_CHESTS_OWNED = OptionIds.of(SECTION, "villageChestsOwned");
  public static final String GRUDGE_FADE_PER_DAY = OptionIds.of(SECTION, "grudgeFadePerDay");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              VILLAGE_CHESTS_OWNED,
              config -> config.jobs().villageChestsOwned(),
              (config, value) -> config.withJobs(config.jobs().withVillageChestsOwned(value))),
          new IntOption<>(
              GRUDGE_FADE_PER_DAY,
              JobConfig.LEAST_GRUDGE_FADE_PER_DAY,
              JobConfig.MOST_GRUDGE_FADE_PER_DAY,
              config -> config.jobs().grudgeFadePerDay(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withJobs(config.jobs().withGrudgeFadePerDay(value)))));

  private static final ConfigSection<HeistCraftConfig> JOB_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private JobOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return JOB_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
