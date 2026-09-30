package com.grahambartley.moredoors.structure;

public record SlidingPanel(int width) {

  public static final int FULL_COVER = 4;
  public static final double EDGE_LEFT_SHOWING = 1.0 / FULL_COVER;

  private static final double ROUNDING = 1.0e-6;

  public SlidingPanel {
    if (width < 1) {
      throw new IllegalArgumentException("A sliding panel must be at least one block wide");
    }
  }

  public double travel() {
    return width - EDGE_LEFT_SHOWING;
  }

  public double offset(final double progress) {
    return clampProgress(progress) * travel();
  }

  public int coverAt(final int fromPocket, final double progress) {
    if (fromPocket < 0 || fromPocket >= width) {
      throw new IllegalArgumentException(
          "Column " + fromPocket + " is not part of a panel " + width + " wide");
    }
    final double extent = width - offset(progress);
    final double covered = Math.max(0.0, Math.min(1.0, extent - fromPocket));
    return (int) Math.ceil(covered * FULL_COVER - ROUNDING);
  }

  private static double clampProgress(final double progress) {
    return Math.max(0.0, Math.min(1.0, progress));
  }
}
