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
  PICKPOCKETED,
  HIT,
  DEATH,
  KNOCKED_OUT,
  SLEEPING,
  CARRIED;

  public String clipName() {
    return name().toLowerCase(Locale.ROOT);
  }

  public boolean followsFeet() {
    return this == WALK || this == RUN;
  }

  public boolean lies() {
    return this == DEATH || this == KNOCKED_OUT || this == SLEEPING || this == CARRIED;
  }

  public static EnemyClip named(final String clipName) {
    return Arrays.stream(values())
        .filter(clip -> clip.clipName().equals(clipName))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("no enemy clip named " + clipName));
  }
}
