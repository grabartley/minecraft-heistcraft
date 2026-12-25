package com.grahambartley.heistcraft.passive;

import java.util.Collection;

public final class Cuts {

  public static final double LEAST_LEFT = 0.2;

  private Cuts() {}

  public static double left(final Collection<Double> shares) {
    return Math.max(
        LEAST_LEFT, shares.stream().mapToDouble(share -> 1.0 - share).reduce(1.0, (a, b) -> a * b));
  }
}
