package com.grahambartley.heistcraft.vault.enemy;

public enum AuditorPhase {
  READING,
  PENALTIES,
  FORECLOSURE;

  private static final double PENALTIES_BELOW = 2.0 / 3.0;
  private static final double FORECLOSURE_BELOW = 1.0 / 3.0;

  public static AuditorPhase of(final double healthFraction) {
    if (healthFraction < FORECLOSURE_BELOW) {
      return FORECLOSURE;
    }
    return healthFraction < PENALTIES_BELOW ? PENALTIES : READING;
  }

  public int levyEveryTicks() {
    return switch (this) {
      case READING -> 100;
      case PENALTIES -> 70;
      case FORECLOSURE -> 45;
    };
  }

  public int levyLines() {
    return switch (this) {
      case READING -> 1;
      case PENALTIES -> 3;
      case FORECLOSURE -> 5;
    };
  }
}
