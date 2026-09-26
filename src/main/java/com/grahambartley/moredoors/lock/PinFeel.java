package com.grahambartley.moredoors.lock;

public enum PinFeel {
  COLD,
  WARM,
  BINDING;

  public static final double WARM_REACH = 3.0;

  public static PinFeel at(final int distance, final int tolerance) {
    if (distance <= tolerance) {
      return BINDING;
    }
    return distance <= tolerance * WARM_REACH ? WARM : COLD;
  }
}
