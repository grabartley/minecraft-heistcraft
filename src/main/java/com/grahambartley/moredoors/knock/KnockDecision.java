package com.grahambartley.moredoors.knock;

public final class KnockDecision {

  private KnockDecision() {}

  public static boolean knocks(
      final boolean door,
      final boolean emptyHanded,
      final boolean creative,
      final boolean spectator,
      final boolean enabled) {
    return door && emptyHanded && !creative && !spectator && enabled;
  }
}
