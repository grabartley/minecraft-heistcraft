package com.grahambartley.heistcraft.vault.enemy;

public enum PursuitOrder {
  HOLD,
  PURSUE,
  RETURN;

  public static PursuitOrder of(final boolean hasTarget, final boolean atPost) {
    if (hasTarget) {
      return PURSUE;
    }
    return atPost ? HOLD : RETURN;
  }
}
