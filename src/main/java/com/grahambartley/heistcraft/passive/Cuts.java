package com.grahambartley.heistcraft.passive;

import java.util.Collection;

public final class Cuts {

  public static final double LEAST_LEFT = 0.2;

  private Cuts() {}

  public static double left(final Collection<Double> shares) {
    return Math.max(
        LEAST_LEFT,
        shares.stream()
            .mapToDouble(share -> 1.0 - Math.clamp(share, 0.0, 1.0))
            .reduce(1.0, (a, b) -> a * b));
  }

  public static double after(final double usual, final double alreadyCut, final double left) {
    return Math.max(alreadyCut * left, Math.min(alreadyCut, usual * LEAST_LEFT));
  }
}
