package com.grahambartley.heistcraft.stealth;

public final class KnifeRules {

  public static final double RANGE = 20.0;
  public static final float DAMAGE = 6.0f;
  public static final float UNAWARE_DAMAGE = 12.0f;

  private KnifeRules() {}

  public static float damage(final boolean unaware) {
    return unaware ? UNAWARE_DAMAGE : DAMAGE;
  }

  public static double rangeLeft(final double flown) {
    return Math.max(0.0, RANGE - flown);
  }
}
