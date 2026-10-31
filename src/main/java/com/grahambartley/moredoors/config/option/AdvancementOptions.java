package com.grahambartley.moredoors.config.option;

import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import java.util.List;

public final class AdvancementOptions {

  public static final String SECTION = "advancements";
  public static final String GOAL_XP = OptionIds.of(SECTION, "advancementGoalXp");
  public static final String CHALLENGE_XP = OptionIds.of(SECTION, "advancementChallengeXp");

  private static final List<ConfigOption<MoreDoorsConfig>> OPTIONS =
      List.of(
          new IntOption<>(
              GOAL_XP,
              AdvancementConfig.LOWEST_XP,
              AdvancementConfig.HIGHEST_XP,
              config -> config.advancements().goalXp(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withAdvancements(config.advancements().withGoalXp(value)))),
          new IntOption<>(
              CHALLENGE_XP,
              AdvancementConfig.LOWEST_XP,
              AdvancementConfig.HIGHEST_XP,
              config -> config.advancements().challengeXp(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withAdvancements(config.advancements().withChallengeXp(value)))));

  private static final ConfigSection<MoreDoorsConfig> ADVANCEMENTS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private AdvancementOptions() {}

  public static ConfigSection<MoreDoorsConfig> section() {
    return ADVANCEMENTS_SECTION;
  }

  public static List<ConfigOption<MoreDoorsConfig>> options() {
    return OPTIONS;
  }
}
