package com.grahambartley.moredoors.lock;

public final class PickBreakage {

  private PickBreakage() {}

  public static boolean breaks(final float chance, final double roll) {
    return roll >= 0.0 && roll < chance;
  }
}
