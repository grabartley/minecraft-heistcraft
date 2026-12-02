package com.grahambartley.heistcraft.client.render.enemy;

public final class GaitCurves {

  public static final float COIN_SPIN = 0.06f;
  private static final float BOB_RATE = 0.08f;
  private static final float BOB_HEIGHT = 1.2f;

  private GaitCurves() {}

  public static float bob(final float age) {
    return (float) Math.sin(age * BOB_RATE) * BOB_HEIGHT;
  }
}
