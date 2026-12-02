package com.grahambartley.heistcraft.vault.enemy;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.AnimationState;

public final class EnemyAnimations {

  private final Map<EnemyClip, AnimationState> states = new EnumMap<>(EnemyClip.class);
  private final ClipWeights weights = new ClipWeights();
  private final Map<EnemyClip, Integer> startedAt = new EnumMap<>(EnemyClip.class);
  private Set<EnemyClip> playing = EnumSet.noneOf(EnemyClip.class);

  public EnemyAnimations() {
    for (final EnemyClip clip : EnemyClip.values()) {
      states.put(clip, new AnimationState());
    }
  }

  public void tick(final int age, final int seed, final EnemyCues cues) {
    final Set<EnemyClip> next = ClipChooser.playing(cues, IdleSchedule.gesture(age, seed));
    weights.tick(next);
    for (final EnemyClip clip : EnemyClip.values()) {
      if (next.contains(clip) && !playing.contains(clip)) {
        states.get(clip).start(age);
        startedAt.put(clip, age);
      } else if (weights.isSilent(clip)) {
        states.get(clip).stop();
      }
    }
    playing = next;
  }

  public Map<EnemyClip, Integer> running(final int age) {
    final Map<EnemyClip, Integer> running = new LinkedHashMap<>();
    playing.forEach(clip -> running.put(clip, age - startedAt.get(clip)));
    return running;
  }

  public AnimationState state(final EnemyClip clip) {
    return states.get(clip);
  }

  public float weight(final EnemyClip clip, final float partialTick) {
    return weights.at(clip, partialTick);
  }
}
