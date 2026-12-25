package com.grahambartley.heistcraft.config;

import com.grahambartley.shared.config.api.ConfigSection;
import com.grahambartley.shared.config.api.Setting;

public record AdvancementConfig(int goalXp, int challengeXp) {

  public static final Setting<Integer> GOAL_XP = Setting.integer("advancementGoalXp", 50, 0, 1000);
  public static final Setting<Integer> CHALLENGE_XP =
      Setting.integer("advancementChallengeXp", 100, 0, 1000);

  static final ConfigSection SECTION = ConfigSection.world("advancements", GOAL_XP, CHALLENGE_XP);

  public static final AdvancementConfig DEFAULT = from(Setting::defaultValue);

  static AdvancementConfig from(final SettingReader settings) {
    return new AdvancementConfig(settings.get(GOAL_XP), settings.get(CHALLENGE_XP));
  }
}
