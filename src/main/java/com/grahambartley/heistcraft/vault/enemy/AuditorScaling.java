package com.grahambartley.heistcraft.vault.enemy;

public final class AuditorScaling {

  public static final double BASE_HEALTH = 200.0;
  public static final double BASE_DAMAGE = 10.0;
  private static final int MOST_STOLEN_READ = 256;
  private static final double HEALTH_PER_STOLEN = 1.5;
  private static final double DAMAGE_PER_STOLEN = 0.04;
  private static final double SHARE_PER_EXTRA_PLAYER = 0.5;
  private static final int LARGEST_PARTY = 5;

  private AuditorScaling() {}

  public static double bonusHealth(final int stolen, final int players) {
    final double total = (BASE_HEALTH + read(stolen) * HEALTH_PER_STOLEN) * partyShare(players);
    return total - BASE_HEALTH;
  }

  public static double bonusDamage(final int stolen) {
    return read(stolen) * DAMAGE_PER_STOLEN;
  }

  private static int read(final int stolen) {
    return Math.clamp(stolen, 0, MOST_STOLEN_READ);
  }

  private static double partyShare(final int players) {
    return 1.0 + SHARE_PER_EXTRA_PLAYER * (Math.clamp(players, 1, LARGEST_PARTY) - 1);
  }
}
