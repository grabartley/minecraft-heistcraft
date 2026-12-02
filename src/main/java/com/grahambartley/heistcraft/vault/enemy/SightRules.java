package com.grahambartley.heistcraft.vault.enemy;

public final class SightRules {

  private static final double REACH = 16.0;
  private static final double SNEAKING_REACH = 8.0;
  private static final double INVISIBLE_REACH = 3.0;
  private static final double FIELD_OF_VIEW_COSINE = 0.2;

  private SightRules() {}

  public static boolean inView(
      final double facingX,
      final double facingZ,
      final double toTargetX,
      final double toTargetZ,
      final boolean sneaking,
      final boolean invisible) {
    final double distance = Math.hypot(toTargetX, toTargetZ);
    if (distance > reach(sneaking, invisible)) {
      return false;
    }
    if (distance == 0.0) {
      return true;
    }
    final double along = (facingX * toTargetX + facingZ * toTargetZ) / distance;
    return along >= FIELD_OF_VIEW_COSINE;
  }

  private static double reach(final boolean sneaking, final boolean invisible) {
    if (invisible) {
      return INVISIBLE_REACH;
    }
    return sneaking ? SNEAKING_REACH : REACH;
  }
}
