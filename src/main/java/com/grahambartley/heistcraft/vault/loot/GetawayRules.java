package com.grahambartley.heistcraft.vault.loot;

public final class GetawayRules {

  public static final float QUIET_RUN_LUCK = 1.0f;

  private GetawayRules() {}

  public static float luck(final float playerLuck, final boolean quietRun) {
    return quietRun ? playerLuck + QUIET_RUN_LUCK : playerLuck;
  }
}
