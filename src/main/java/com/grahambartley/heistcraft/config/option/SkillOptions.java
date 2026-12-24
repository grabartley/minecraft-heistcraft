package com.grahambartley.heistcraft.config.option;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.SkillConfig;
import java.util.List;

public final class SkillOptions {

  public static final String SECTION = "skills";
  public static final String SKILLS_ENABLED = OptionIds.of(SECTION, "skillsEnabled");
  public static final String SKILL_XP_SCALE = OptionIds.of(SECTION, "skillXpScale");

  private static final List<ConfigOption<HeistCraftConfig>> OPTIONS =
      List.of(
          new BooleanOption<>(
              SKILLS_ENABLED,
              config -> config.skills().skillsEnabled(),
              (config, value) -> config.withSkills(config.skills().withSkillsEnabled(value))),
          new IntOption<>(
              SKILL_XP_SCALE,
              SkillConfig.LOWEST_SKILL_XP_SCALE,
              SkillConfig.HIGHEST_SKILL_XP_SCALE,
              config -> config.skills().skillXpScale(),
              (config, value) ->
                  ConfigChange.accepted(
                      config.withSkills(config.skills().withSkillXpScale(value)))));

  private static final ConfigSection<HeistCraftConfig> SKILLS_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private SkillOptions() {}

  public static ConfigSection<HeistCraftConfig> section() {
    return SKILLS_SECTION;
  }

  public static List<ConfigOption<HeistCraftConfig>> options() {
    return OPTIONS;
  }
}
