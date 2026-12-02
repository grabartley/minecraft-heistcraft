package com.grahambartley.heistcraft.vault.failsafe;

public final class ChainSchedule {

  private static final double LAST_PHASE_STARTS = 1.0 / 3.0;

  private ChainSchedule() {}

  public static int cutsDue(final double healthFraction, final int chains) {
    if (chains == 0 || healthFraction >= LAST_PHASE_STARTS) {
      return 0;
    }
    final double through = 1.0 - Math.max(healthFraction, 0.0) / LAST_PHASE_STARTS;
    return Math.min(chains, 1 + (int) (through * (chains - 1)));
  }
}
