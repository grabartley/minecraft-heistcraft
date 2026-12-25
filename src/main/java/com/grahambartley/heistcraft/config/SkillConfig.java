package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;
import com.grahambartley.shared.config.api.SettingUnit;

public record SkillConfig(boolean skillsEnabled, int skillXpScale) {

  public static final Setting<Boolean> SKILLS_ENABLED = Setting.bool("skillsEnabled", true);
  public static final Setting<Integer> SKILL_XP_SCALE =
      Setting.integer("skillXpScale", 100, 10, 500).unit(SettingUnit.PERCENT);

  public static final String SECTION_ID = "skills";

  static final ConfigSection SECTION =
      ConfigSection.world(SECTION_ID, SKILLS_ENABLED, SKILL_XP_SCALE);

  public static final SkillConfig DEFAULT = from(Setting::defaultValue);

  static SkillConfig from(final SettingReader settings) {
    return new SkillConfig(settings.get(SKILLS_ENABLED), settings.get(SKILL_XP_SCALE));
  }

  public int scaled(final int experience) {
    return Math.toIntExact(Math.round(experience * skillXpScale / 100.0));
  }
}
