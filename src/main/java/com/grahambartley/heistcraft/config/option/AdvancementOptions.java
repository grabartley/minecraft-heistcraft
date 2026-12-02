package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.AdvancementConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;

public final class AdvancementOptions {

  public static final String SECTION = "advancements";
  public static final String GOAL_XP = OptionIds.of(SECTION, "advancementGoalXp");
  public static final String CHALLENGE_XP = OptionIds.of(SECTION, "advancementChallengeXp");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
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

  private static final ConfigSection<HeistCraftConfig> ADVANCEMENTS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private AdvancementOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return ADVANCEMENTS_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
