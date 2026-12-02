package com.grahambartley.heistcraft.vault.enemy;

public final class ShieldArc {

  private static final double COVERED_COSINE = 0.1;

  private ShieldArc() {}

  public static boolean covers(
      final double facingX, final double facingZ, final double toSourceX, final double toSourceZ) {
    final double distance = Math.hypot(toSourceX, toSourceZ);
    return distance > 0.0
        && (facingX * toSourceX + facingZ * toSourceZ) / distance >= COVERED_COSINE;
  }
}
