package com.grahambartley.heistcraft.client.render.siren;

public final class SirenTiming {

  public static final double DEGREES_PER_TICK = 6.0;
  public static final double PULSE_TICKS = 40.0;

  private SirenTiming() {}

  public static double beamDegrees(final double worldTicks) {
    return (worldTicks * DEGREES_PER_TICK) % 360.0;
  }

  public static double pulse(final double worldTicks) {
    return 0.5 - 0.5 * Math.cos(2.0 * Math.PI * (worldTicks % PULSE_TICKS) / PULSE_TICKS);
  }
}
