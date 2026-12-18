package com.grahambartley.heistcraft.gametest.audit;

public record Stride(double rise, double drop, boolean climbs) {

  public static final double STEP = 0.6;
  public static final double PLAN_JUMP = 1.0;
  public static final double TRUE_JUMP = 1.25;
  public static final double SAFE_DROP = 3.0;

  public static final Stride WALK = new Stride(PLAN_JUMP, SAFE_DROP, true);
  public static final Stride ESCAPE = new Stride(TRUE_JUMP, SAFE_DROP, true);
  public static final Stride STEPS_ONLY = new Stride(STEP, SAFE_DROP, true);
  public static final Stride MOB = new Stride(PLAN_JUMP, SAFE_DROP, false);
}
