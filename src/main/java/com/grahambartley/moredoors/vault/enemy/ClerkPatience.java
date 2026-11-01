package com.grahambartley.moredoors.vault.enemy;

public final class ClerkPatience {

  public static final int IGNORED_TICKS = 160;

  private int ignored;

  public boolean tick(final boolean playerNearby, final boolean hurt) {
    if (hurt || !playerNearby) {
      ignored = 0;
      return false;
    }
    ignored++;
    if (ignored < IGNORED_TICKS) {
      return false;
    }
    ignored = 0;
    return true;
  }
}
