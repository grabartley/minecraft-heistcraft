package com.grahambartley.heistcraft.config;

public record AdvancementConfig(int goalXp, int challengeXp) {

  public static final int LOWEST_XP = 0;
  public static final int HIGHEST_XP = 1000;
  public static final int DEFAULT_GOAL_XP = 50;
  public static final int DEFAULT_CHALLENGE_XP = 100;

  public static final AdvancementConfig DEFAULT =
      new AdvancementConfig(DEFAULT_GOAL_XP, DEFAULT_CHALLENGE_XP);

  public AdvancementConfig {
    goalXp = clampXp(goalXp);
    challengeXp = clampXp(challengeXp);
  }

  public AdvancementConfig withGoalXp(final int updated) {
    return new AdvancementConfig(updated, challengeXp);
  }

  public AdvancementConfig withChallengeXp(final int updated) {
    return new AdvancementConfig(goalXp, updated);
  }

  private static int clampXp(final int xp) {
    return Math.clamp(xp, LOWEST_XP, HIGHEST_XP);
  }
}
