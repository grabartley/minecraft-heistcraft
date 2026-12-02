package com.grahambartley.heistcraft.vault.enemy;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

public final class ClipChooser {

  private ClipChooser() {}

  public static Set<EnemyClip> playing(final EnemyCues cues, final Optional<EnemyClip> gesture) {
    if (cues.dead()) {
      return EnumSet.of(EnemyClip.DEATH);
    }
    final Set<EnemyClip> playing = EnumSet.noneOf(EnemyClip.class);
    if (cues.moving()) {
      playing.add(cues.running() ? EnemyClip.RUN : EnemyClip.WALK);
    } else {
      playing.add(EnemyClip.IDLE);
      if (!cues.acting() && !cues.windingUp()) {
        gesture.ifPresent(playing::add);
      }
    }
    if (cues.acting()) {
      playing.add(EnemyClip.ACTION);
    } else if (cues.windingUp()) {
      playing.add(EnemyClip.WINDUP);
    }
    if (cues.reacting()) {
      playing.add(EnemyClip.REACT);
    }
    if (cues.hurt()) {
      playing.add(EnemyClip.HIT);
    }
    return playing;
  }
}
