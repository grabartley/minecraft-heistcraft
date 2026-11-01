package com.grahambartley.moredoors.client.render.enemy;

public final class GaitCurves {

  public static final float SPRINT_LEAN = 0.45f;
  public static final float CLUTCH = -1.0f;
  public static final float CLUTCH_IN = 0.3f;
  public static final float COWER = 0.35f;
  public static final float COWER_FORWARD = 2.0f;
  public static final float BRACED = -0.12f;
  public static final float COIN_SPIN = 0.06f;
  private static final float STRIDE_RATE = 0.6662f;
  private static final float STRIDE_REACH = 1.2f;
  private static final float ARM_REACH = 0.7f;
  private static final float PUMP_REACH = 0.5f;
  private static final float OVERHEAD_REACH = 2.2f;
  private static final float JINGLE_REACH = 0.35f;
  private static final float BOB_RATE = 0.08f;
  private static final float BOB_HEIGHT = 1.2f;
  private static final float IDLE_RATE = 0.05f;
  private static final float IDLE_REACH = 0.04f;
  private static final float PI = (float) Math.PI;

  private GaitCurves() {}

  public static float stride(final float limbAngle, final float limbDistance) {
    return (float) Math.cos(limbAngle * STRIDE_RATE) * STRIDE_REACH * limbDistance;
  }

  public static float armStride(final float limbAngle, final float limbDistance) {
    return (float) Math.cos(limbAngle * STRIDE_RATE) * ARM_REACH * limbDistance;
  }

  public static float pump(final float limbAngle) {
    return (float) Math.sin(limbAngle * STRIDE_RATE) * PUMP_REACH;
  }

  public static float overhead(final float swingProgress) {
    return -(float) Math.sin(swingProgress * PI) * OVERHEAD_REACH;
  }

  public static float jingle(final float limbAngle, final float limbDistance, final float age) {
    return (float) Math.sin(limbAngle * STRIDE_RATE * 2.0f) * JINGLE_REACH * limbDistance
        + (float) Math.sin(age * IDLE_RATE) * IDLE_REACH;
  }

  public static float bob(final float age) {
    return (float) Math.sin(age * BOB_RATE) * BOB_HEIGHT;
  }
}
