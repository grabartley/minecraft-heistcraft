package com.grahambartley.heistcraft.vault.loot;

public final class BoxScreenSize {

  public static final int SLOTS_PER_ROW = 9;
  public static final int MOST_ROWS = 6;

  private BoxScreenSize() {}

  public static int rows(final int stacks) {
    final int needed = Math.ceilDiv(stacks, SLOTS_PER_ROW);
    return Math.clamp(needed, 1, MOST_ROWS);
  }
}
