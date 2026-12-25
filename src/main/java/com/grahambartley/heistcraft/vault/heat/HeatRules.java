package com.grahambartley.heistcraft.vault.heat;

import java.util.Map;
import java.util.UUID;

public final class HeatRules {

  public static final int COOLED_PER_SECOND_IN_TENTHS = 2;
  private static final int PERCENT = 100;
  private static final int TENTHS = 10;

  private HeatRules() {}

  public static boolean counts(final HeatSource source, final HeatBand band) {
    return !band.atLeast(HeatBand.ALARM)
        || source == HeatSource.TRIPWIRE
        || source == HeatSource.EXTRA_BOX;
  }

  public static int gained(final int amount, final int gainPercent) {
    return amount == 0 ? 0 : Math.max(1, amount * gainPercent / PERCENT);
  }

  public static int inSecond(final int perSecond, final double left, final long second) {
    final double kept = perSecond * left;
    return (int) (Math.floor((second + 1) * kept) - Math.floor(second * kept));
  }

  public static int highestFrom(final HeatSource source, final int failsafeFloor) {
    return counts(source, HeatBand.ALARM) ? HeatBand.MAX_HEAT : failsafeFloor - 1;
  }

  public static int raised(final int heat, final int gain, final int highest) {
    return Math.clamp((long) heat + gain, 0, highest);
  }

  public static boolean cools(final HeatBand band, final boolean bellringerRunning) {
    return band == HeatBand.QUIET || (band == HeatBand.STIRRING && !bellringerRunning);
  }

  public static int coolingTenths(final int coolingPercent) {
    return COOLED_PER_SECOND_IN_TENTHS * coolingPercent / PERCENT;
  }

  public static int wholeHeat(final int tenths) {
    return tenths / TENTHS;
  }

  public static int tenthsLeft(final int tenths) {
    return tenths % TENTHS;
  }

  public static boolean countsAsInside(
      final boolean present,
      final Map<UUID, Long> heldUntil,
      final long now,
      final boolean rearmDue) {
    return present || !rearmDue && heldUntil.values().stream().anyMatch(until -> until > now);
  }

  public static boolean resets(
      final long now, final long lastInside, final int resetMinutes, final boolean anyoneInside) {
    return !anyoneInside && now - lastInside >= resetMinutes * 60L * 20L;
  }
}
