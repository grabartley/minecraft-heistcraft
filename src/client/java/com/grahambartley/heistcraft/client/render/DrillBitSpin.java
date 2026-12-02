package com.grahambartley.heistcraft.client.render;

public final class DrillBitSpin {

  public static final float DEGREES_PER_TICK = 40.0f;
  private static final float WHOLE_TURN = 360.0f;

  private DrillBitSpin() {}

  public static float degreesAt(final boolean running, final double ticks) {
    return running ? (float) (ticks * DEGREES_PER_TICK % WHOLE_TURN) : 0.0f;
  }
}
