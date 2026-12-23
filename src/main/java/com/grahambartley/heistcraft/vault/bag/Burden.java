package com.grahambartley.heistcraft.vault.bag;

public enum Burden {
  NONE(0.0),
  SLOWED(-0.10),
  DRAGGED(-0.25);

  public static final int SLOWED_OVER = 50;
  public static final int DRAGGED_OVER = 80;

  private final double speedLost;

  Burden(final double speedLost) {
    this.speedLost = speedLost;
  }

  public static Burden of(final int weight) {
    if (weight > DRAGGED_OVER) {
      return DRAGGED;
    }
    return weight > SLOWED_OVER ? SLOWED : NONE;
  }

  public double speedLost() {
    return speedLost;
  }
}
