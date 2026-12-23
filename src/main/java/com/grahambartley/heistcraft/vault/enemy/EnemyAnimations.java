package com.grahambartley.heistcraft.vault.enemy;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.AnimationState;

public final class EnemyAnimations {

  private static final int LONG_AGO = 200;

  private final Map<EnemyClip, AnimationState> states = new EnumMap<>(EnemyClip.class);
  private final ClipWeights weights = new ClipWeights();
  private final Map<EnemyClip, Integer> startedAt = new EnumMap<>(EnemyClip.class);
  private Set<EnemyClip> playing = EnumSet.noneOf(EnemyClip.class);
  private boolean seen;

  public EnemyAnimations() {
    for (final EnemyClip clip : EnemyClip.values()) {
      states.put(clip, new AnimationState());
    }
  }

  public void tick(final int age, final int seed, final EnemyCues cues) {
    final Set<EnemyClip> next = ClipChooser.playing(cues, IdleSchedule.gesture(age, seed));
    final boolean alreadyDown = !seen || playing.stream().anyMatch(EnemyClip::lies);
    if (seen) {
      weights.tick(next);
    } else {
      weights.settle(next);
    }
    for (final EnemyClip clip : EnemyClip.values()) {
      if (next.contains(clip) && !playing.contains(clip)) {
        start(clip, age, clip.lies() && alreadyDown);
      } else if (weights.isSilent(clip)) {
        states.get(clip).stop();
      }
    }
    playing = next;
    seen = true;
  }

  private void start(final EnemyClip clip, final int age, final boolean settled) {
    if (settled) {
      states.get(clip).start(age - LONG_AGO);
      startedAt.remove(clip);
    } else {
      states.get(clip).start(age);
      startedAt.put(clip, age);
    }
  }

  public Map<EnemyClip, Integer> running(final int age) {
    final Map<EnemyClip, Integer> running = new LinkedHashMap<>();
    playing.stream()
        .filter(startedAt::containsKey)
        .forEach(clip -> running.put(clip, age - startedAt.get(clip)));
    return running;
  }

  public AnimationState state(final EnemyClip clip) {
    return states.get(clip);
  }

  public float weight(final EnemyClip clip, final float partialTick) {
    return weights.at(clip, partialTick);
  }
}
