package com.grahambartley.heistcraft.client.sound;

public final class SoundFalloff {

  private SoundFalloff() {}

  public static float gain(final double distance, final int radius) {
    if (radius <= 0 || distance >= radius) {
      return 0.0f;
    }
    return (float) (1.0 - Math.max(0.0, distance) / radius);
  }
}
