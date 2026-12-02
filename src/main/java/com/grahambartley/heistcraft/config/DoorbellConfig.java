package com.grahambartley.heistcraft.config;

public record DoorbellConfig(boolean enabled, int radius, int volume, int cooldownTicks) {

  public static final boolean DEFAULT_ENABLED = true;
  public static final int DEFAULT_RADIUS = 24;
  public static final int DEFAULT_VOLUME = 80;
  public static final int DEFAULT_COOLDOWN_TICKS = 40;
  public static final int SHORTEST_COOLDOWN_TICKS = 0;
  public static final int LONGEST_COOLDOWN_TICKS = 1200;

  public static final DoorbellConfig DEFAULT =
      new DoorbellConfig(DEFAULT_ENABLED, DEFAULT_RADIUS, DEFAULT_VOLUME, DEFAULT_COOLDOWN_TICKS);

  public DoorbellConfig {
    radius = SoundReach.clampRadius(radius);
    volume = SoundReach.clampVolume(volume);
    cooldownTicks =
        Math.clamp((long) cooldownTicks, SHORTEST_COOLDOWN_TICKS, LONGEST_COOLDOWN_TICKS);
  }

  public DoorbellConfig withEnabled(final boolean updated) {
    return new DoorbellConfig(updated, radius, volume, cooldownTicks);
  }

  public DoorbellConfig withRadius(final int updated) {
    return new DoorbellConfig(enabled, updated, volume, cooldownTicks);
  }

  public DoorbellConfig withVolume(final int updated) {
    return new DoorbellConfig(enabled, radius, updated, cooldownTicks);
  }

  public DoorbellConfig withCooldownTicks(final int updated) {
    return new DoorbellConfig(enabled, radius, volume, updated);
  }
}
