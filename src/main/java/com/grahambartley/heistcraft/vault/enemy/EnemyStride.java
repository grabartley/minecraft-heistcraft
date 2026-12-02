package com.grahambartley.heistcraft.vault.enemy;

public record EnemyStride(float walkLimbs, float runLimbs) {

  public static EnemyStride of(final float limbs) {
    return new EnemyStride(limbs, limbs);
  }

  public float limbs(final EnemyClip clip) {
    return clip == EnemyClip.RUN ? runLimbs : walkLimbs;
  }
}
