package com.grahambartley.heistcraft.vault.enemy;

import java.util.Set;

public final class ClipWeights {

  private static final float FADE_PER_TICK = 0.34f;
  private static final float GET_UP_PER_TICK = 0.1f;

  private final float[] current = new float[EnemyClip.values().length];
  private final float[] previous = new float[EnemyClip.values().length];

  public void tick(final Set<EnemyClip> playing) {
    final boolean lying = playing.stream().anyMatch(EnemyClip::lies);
    for (final EnemyClip clip : EnemyClip.values()) {
      final int slot = clip.ordinal();
      final float fadeOut = clip.lies() && !lying ? GET_UP_PER_TICK : FADE_PER_TICK;
      previous[slot] = current[slot];
      current[slot] =
          playing.contains(clip)
              ? Math.min(1.0f, current[slot] + FADE_PER_TICK)
              : Math.max(0.0f, current[slot] - fadeOut);
    }
  }

  public void settle(final Set<EnemyClip> playing) {
    for (final EnemyClip clip : EnemyClip.values()) {
      current[clip.ordinal()] = playing.contains(clip) ? 1.0f : 0.0f;
      previous[clip.ordinal()] = current[clip.ordinal()];
    }
  }

  public float at(final EnemyClip clip, final float partialTick) {
    final int slot = clip.ordinal();
    return previous[slot] + (current[slot] - previous[slot]) * partialTick;
  }

  public boolean isSilent(final EnemyClip clip) {
    return current[clip.ordinal()] == 0.0f && previous[clip.ordinal()] == 0.0f;
  }
}
