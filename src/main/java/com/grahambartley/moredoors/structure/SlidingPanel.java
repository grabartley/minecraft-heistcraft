package com.grahambartley.moredoors.structure;

public record SlidingPanel(int length, boolean stowsClear) {

  public static final int FULL_COVER = 4;
  public static final double EDGE_LEFT_SHOWING = 1.0 / FULL_COVER;

  private static final double ROUNDING = 1.0e-6;

  public SlidingPanel {
    if (length < 1) {
      throw new IllegalArgumentException("A sliding panel must be at least one block long");
    }
  }

  public SlidingPanel(final int length) {
    this(length, false);
  }

  public static SlidingPanel of(final DoorStructure structure) {
    return structure.motion().rises()
        ? new SlidingPanel(structure.height(), true)
        : new SlidingPanel(structure.width());
  }

  public double travel() {
    return length - EDGE_LEFT_SHOWING;
  }

  public double offset(final double progress) {
    return clampProgress(progress) * travel();
  }

  public int coverAt(final int fromPocket, final double progress) {
    if (fromPocket < 0 || fromPocket >= length) {
      throw new IllegalArgumentException(
          "Cell " + fromPocket + " is not part of a panel " + length + " long");
    }
    if (stowsClear && clampProgress(progress) >= 1.0) {
      return 0;
    }
    final double extent = length - offset(progress);
    final double covered = Math.max(0.0, Math.min(1.0, extent - fromPocket));
    return (int) Math.ceil(covered * FULL_COVER - ROUNDING);
  }

  private static double clampProgress(final double progress) {
    return Math.max(0.0, Math.min(1.0, progress));
  }
}
