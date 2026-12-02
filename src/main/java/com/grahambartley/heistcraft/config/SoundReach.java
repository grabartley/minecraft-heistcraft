package com.grahambartley.heistcraft.config;

public final class SoundReach {

  public static final int SMALLEST_RADIUS = 1;
  public static final int LARGEST_RADIUS = 64;
  public static final int QUIETEST_VOLUME = 1;
  public static final int LOUDEST_VOLUME = 100;

  private SoundReach() {}

  public static int clampRadius(final int radius) {
    return Math.clamp((long) radius, SMALLEST_RADIUS, LARGEST_RADIUS);
  }

  public static int clampVolume(final int volume) {
    return Math.clamp((long) volume, QUIETEST_VOLUME, LOUDEST_VOLUME);
  }

  public static float gainOf(final int volume) {
    return clampVolume(volume) / (float) LOUDEST_VOLUME;
  }
}
