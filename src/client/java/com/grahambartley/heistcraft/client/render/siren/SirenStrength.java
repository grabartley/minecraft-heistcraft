package com.grahambartley.heistcraft.client.render.siren;

public final class SirenStrength {

  public static final double STEP_PER_TICK = 1.0 / 30.0;

  private SirenStrength() {}

  public static double next(final double current, final boolean wanted) {
    final double target = wanted ? 1.0 : 0.0;
    return current < target
        ? Math.min(target, current + STEP_PER_TICK)
        : Math.max(target, current - STEP_PER_TICK);
  }
}
