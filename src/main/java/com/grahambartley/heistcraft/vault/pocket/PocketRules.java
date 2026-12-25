package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.shared.awareness.api.ViewCone;

public final class PocketRules {

  public static final int TICKS = 40;
  public static final int IMPRESSION_TICKS = 60;
  public static final double REACH = 1.5;

  private PocketRules() {}

  public static boolean mayStart(final Approach approach) {
    return mayGoOn(approach)
        && (approach.lying() ? !approach.sneaking() : behindOrBeside(approach.yawOff()));
  }

  public static boolean mayGoOn(final Approach approach) {
    return approach.gap() <= REACH && (approach.lying() || approach.sneaking());
  }

  static boolean behindOrBeside(final double yawOff) {
    return Math.abs(yawOff) > ViewCone.EYES.halfWidth();
  }

  public record Approach(boolean lying, boolean sneaking, double gap, double yawOff) {}
}
