package com.grahambartley.heistcraft.vault.enemy;

import java.util.Arrays;
import java.util.Locale;

public enum EnemyClip {
  IDLE,
  IDLE_ONE,
  IDLE_TWO,
  WALK,
  RUN,
  WINDUP,
  ACTION,
  REACT,
  HIT,
  DEATH;

  public String clipName() {
    return name().toLowerCase(Locale.ROOT);
  }

  public boolean followsFeet() {
    return this == WALK || this == RUN;
  }

  public static EnemyClip named(final String clipName) {
    return Arrays.stream(values())
        .filter(clip -> clip.clipName().equals(clipName))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("no enemy clip named " + clipName));
  }
}
