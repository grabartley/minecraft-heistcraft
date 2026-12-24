package com.grahambartley.heistcraft.vault.enemy;

public final class SquadSize {

  private static final int BASE = 2;
  private static final int PER_EXTRA_PLAYER = 1;
  private static final int FOR_A_NOTORIOUS_RAISER = 1;
  private static final int LARGEST_PARTY = 8;
  private static final int PERCENT = 100;

  private SquadSize() {}

  public static int of(final int players, final int enemyScale, final boolean notoriousRaiser) {
    final int party = Math.clamp(players, 1, LARGEST_PARTY);
    final int size = BASE + PER_EXTRA_PLAYER * (party - 1);
    final int scaled = Math.max(1, (size * enemyScale + PERCENT / 2) / PERCENT);
    return notoriousRaiser ? scaled + FOR_A_NOTORIOUS_RAISER : scaled;
  }
}
