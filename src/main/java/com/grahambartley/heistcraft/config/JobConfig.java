package com.grahambartley.heistcraft.config;

public record JobConfig(boolean villageChestsOwned, int grudgeFadePerDay) {

  public static final boolean DEFAULT_VILLAGE_CHESTS_OWNED = true;
  public static final int DEFAULT_GRUDGE_FADE_PER_DAY = 20;
  public static final int LEAST_GRUDGE_FADE_PER_DAY = 1;
  public static final int MOST_GRUDGE_FADE_PER_DAY = 200;

  public static final JobConfig DEFAULT =
      new JobConfig(DEFAULT_VILLAGE_CHESTS_OWNED, DEFAULT_GRUDGE_FADE_PER_DAY);

  public JobConfig {
    grudgeFadePerDay =
        Math.clamp(grudgeFadePerDay, LEAST_GRUDGE_FADE_PER_DAY, MOST_GRUDGE_FADE_PER_DAY);
  }

  public JobConfig withVillageChestsOwned(final boolean updated) {
    return new JobConfig(updated, grudgeFadePerDay);
  }

  public JobConfig withGrudgeFadePerDay(final int updated) {
    return new JobConfig(villageChestsOwned, updated);
  }
}
