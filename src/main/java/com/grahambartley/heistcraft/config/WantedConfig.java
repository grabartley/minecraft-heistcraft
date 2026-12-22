package com.grahambartley.heistcraft.config;

public record WantedConfig(
    boolean wantedEnabled,
    boolean bountyPartiesEnabled,
    int wantedDecayDays,
    int bountyIntervalMinutes) {

  public static final boolean DEFAULT_WANTED_ENABLED = true;
  public static final boolean DEFAULT_BOUNTY_PARTIES_ENABLED = true;
  public static final int DEFAULT_WANTED_DECAY_DAYS = 2;
  public static final int FEWEST_WANTED_DECAY_DAYS = 1;
  public static final int MOST_WANTED_DECAY_DAYS = 30;
  public static final int DEFAULT_BOUNTY_INTERVAL_MINUTES = 20;
  public static final int FEWEST_BOUNTY_INTERVAL_MINUTES = 5;
  public static final int MOST_BOUNTY_INTERVAL_MINUTES = 120;

  public static final WantedConfig DEFAULT =
      new WantedConfig(
          DEFAULT_WANTED_ENABLED,
          DEFAULT_BOUNTY_PARTIES_ENABLED,
          DEFAULT_WANTED_DECAY_DAYS,
          DEFAULT_BOUNTY_INTERVAL_MINUTES);

  public WantedConfig {
    wantedDecayDays =
        Math.clamp(wantedDecayDays, FEWEST_WANTED_DECAY_DAYS, MOST_WANTED_DECAY_DAYS);
    bountyIntervalMinutes =
        Math.clamp(
            bountyIntervalMinutes, FEWEST_BOUNTY_INTERVAL_MINUTES, MOST_BOUNTY_INTERVAL_MINUTES);
  }

  public WantedConfig withWantedEnabled(final boolean updated) {
    return new WantedConfig(updated, bountyPartiesEnabled, wantedDecayDays, bountyIntervalMinutes);
  }

  public WantedConfig withBountyPartiesEnabled(final boolean updated) {
    return new WantedConfig(wantedEnabled, updated, wantedDecayDays, bountyIntervalMinutes);
  }

  public WantedConfig withWantedDecayDays(final int updated) {
    return new WantedConfig(wantedEnabled, bountyPartiesEnabled, updated, bountyIntervalMinutes);
  }

  public WantedConfig withBountyIntervalMinutes(final int updated) {
    return new WantedConfig(wantedEnabled, bountyPartiesEnabled, wantedDecayDays, updated);
  }

  public boolean sendsBountyParties() {
    return wantedEnabled && bountyPartiesEnabled;
  }
}
