package com.grahambartley.heistcraft.vault.enemy;

public enum PursuitOrder {
  HOLD,
  PURSUE,
  SEARCH,
  RETURN;

  public static PursuitOrder of(
      final boolean hasTarget, final boolean hasLastSeen, final boolean atPost) {
    if (hasTarget) {
      return PURSUE;
    }
    if (hasLastSeen) {
      return SEARCH;
    }
    return atPost ? HOLD : RETURN;
  }
}
