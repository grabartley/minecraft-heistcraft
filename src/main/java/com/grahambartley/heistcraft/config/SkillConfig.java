package com.grahambartley.heistcraft.config;

public record SkillConfig(boolean skillsEnabled, int skillXpScale) {

  public static final boolean DEFAULT_SKILLS_ENABLED = true;
  public static final int DEFAULT_SKILL_XP_SCALE = 100;
  public static final int LOWEST_SKILL_XP_SCALE = 10;
  public static final int HIGHEST_SKILL_XP_SCALE = 500;

  public static final SkillConfig DEFAULT =
      new SkillConfig(DEFAULT_SKILLS_ENABLED, DEFAULT_SKILL_XP_SCALE);

  public SkillConfig {
    skillXpScale = Math.clamp(skillXpScale, LOWEST_SKILL_XP_SCALE, HIGHEST_SKILL_XP_SCALE);
  }

  public SkillConfig withSkillsEnabled(final boolean updated) {
    return new SkillConfig(updated, skillXpScale);
  }

  public SkillConfig withSkillXpScale(final int updated) {
    return new SkillConfig(skillsEnabled, updated);
  }

  public int scaled(final int experience) {
    return Math.toIntExact(Math.round(experience * skillXpScale / 100.0));
  }
}
