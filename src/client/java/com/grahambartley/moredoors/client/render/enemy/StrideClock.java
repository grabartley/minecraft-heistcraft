package com.grahambartley.moredoors.client.render.enemy;

public final class StrideClock {

  private static final float MILLIS_PER_SECOND = 1000.0f;

  private StrideClock() {}

  public static long millis(
      final float limbAngle, final float limbsPerCycle, final float clipSeconds) {
    final float cycles = limbAngle / limbsPerCycle;
    final float phase = cycles - (float) Math.floor(cycles);
    return (long) (phase * clipSeconds * MILLIS_PER_SECOND);
  }
}
