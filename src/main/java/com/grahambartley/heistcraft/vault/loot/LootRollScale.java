package com.grahambartley.heistcraft.vault.loot;

public final class LootRollScale {

  private static final float PERCENT = 100.0f;

  private LootRollScale() {}

  public static int scaled(final float rolls, final int scalePercent, final float chance) {
    if (rolls <= 0.0f) {
      return 0;
    }
    final float scaled = rolls * scalePercent / PERCENT;
    final int whole = (int) scaled;
    final int extra = chance < scaled - whole ? 1 : 0;
    return Math.max(1, whole + extra);
  }
}
