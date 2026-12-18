package com.grahambartley.heistcraft.vault.disguise;

public final class SuspicionRules {

  public static final int FULL = 100;
  public static final int TENTHS = 10;
  public static final int FULL_TENTHS = FULL * TENTHS;
  public static final double CLOSE_REACH = 4.0;
  public static final int CLOSE_PER_SECOND = 5;
  public static final int SPRINTING_PER_SECOND = 10;
  public static final int ARMED_PER_SECOND = 15;
  public static final int LOOT_BAG_PER_SECOND = 10;
  public static final int STAFF_ONLY_PER_SECOND = 8;
  public static final int FALL_PER_SECOND = 5;
  private static final int PERCENT = 100;

  private SuspicionRules() {}

  public static int risePerSecond(final Watch watch) {
    int rise = 0;
    if (watch.close()) {
      rise += CLOSE_PER_SECOND;
    }
    if (watch.sprinting()) {
      rise += SPRINTING_PER_SECOND;
    }
    if (watch.armed()) {
      rise += ARMED_PER_SECOND;
    }
    if (watch.carryingLoot()) {
      rise += LOOT_BAG_PER_SECOND;
    }
    if (watch.staffOnly()) {
      rise += STAFF_ONLY_PER_SECOND;
    }
    return rise;
  }

  public static int nextTenths(final int tenths, final Watch watch, final int gainPercent) {
    if (!watch.seen()) {
      return fallen(tenths);
    }
    final long rise = (long) risePerSecond(watch) * TENTHS * gainPercent / PERCENT;
    return (int) Math.min(FULL_TENTHS, tenths + rise);
  }

  public static int fallen(final int tenths) {
    return Math.max(0, tenths - FALL_PER_SECOND * TENTHS);
  }

  public static int shown(final int tenths) {
    return tenths / TENTHS;
  }

  public static boolean blown(final int tenths) {
    return tenths >= FULL_TENTHS;
  }

  public record Watch(
      boolean seen,
      boolean close,
      boolean sprinting,
      boolean armed,
      boolean carryingLoot,
      boolean staffOnly) {

    public static final Watch UNSEEN = new Watch(false, false, false, false, false, false);
  }
}
