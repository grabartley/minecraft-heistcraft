package com.grahambartley.heistcraft.config;

public record KnockConfig(boolean enabled, int radius, int volume) {

  public static final boolean DEFAULT_ENABLED = true;
  public static final int DEFAULT_RADIUS = 16;
  public static final int DEFAULT_VOLUME = 100;

  public static final KnockConfig DEFAULT =
      new KnockConfig(DEFAULT_ENABLED, DEFAULT_RADIUS, DEFAULT_VOLUME);

  public KnockConfig {
    radius = SoundReach.clampRadius(radius);
    volume = SoundReach.clampVolume(volume);
  }

  public KnockConfig withEnabled(final boolean updated) {
    return new KnockConfig(updated, radius, volume);
  }

  public KnockConfig withRadius(final int updated) {
    return new KnockConfig(enabled, updated, volume);
  }

  public KnockConfig withVolume(final int updated) {
    return new KnockConfig(enabled, radius, updated);
  }
}
