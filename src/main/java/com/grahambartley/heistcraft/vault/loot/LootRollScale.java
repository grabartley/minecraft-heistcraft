package com.grahambartley.heistcraft.vault.loot;

public final class LootRollScale {

  private static final float PERCENT = 100.0f;

  private LootRollScale() {}

  public static int scaled(final float rolls, final int scalePercent, final float chance) {
    if (rolls <= 0.0f) {
      return 0;
    }
    return Math.max(1, shared(rolls, scalePercent, chance));
  }

  public static int shared(final float amount, final int percent, final float chance) {
    final float shared = amount * percent / PERCENT;
    final int whole = (int) shared;
    return chance < shared - whole ? whole + 1 : whole;
  }
}
