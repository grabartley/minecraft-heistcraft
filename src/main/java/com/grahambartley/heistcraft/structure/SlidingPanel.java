package com.grahambartley.heistcraft.structure;

public record SlidingPanel(double length) {

  public static final int FULL_COVER = 4;
  public static final double EDGE_LEFT_SHOWING = 1.0 / FULL_COVER;
  public static final double SHORTEST = 0.5;

  private static final double ROUNDING = 1.0e-6;

  public SlidingPanel {
    if (length < SHORTEST) {
      throw new IllegalArgumentException("A sliding panel must be at least half a block long");
    }
  }

  public static SlidingPanel of(final DoorStructure structure) {
    if (structure.motion().parts()) {
      return new SlidingPanel(structure.width() / 2.0);
    }
    return structure.motion().rises()
        ? new SlidingPanel(structure.height())
        : new SlidingPanel(structure.width());
  }

  public static int movingWidth(final DoorStructure structure) {
    return structure.motion().parts() ? Math.max(1, structure.width() / 2) : structure.width();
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
    return quarters(coveredFrom(fromPocket, progress));
  }

  public int middleCoverAt(final double progress) {
    if (length == Math.floor(length)) {
      throw new IllegalArgumentException(
          "Only a panel that ends half way across a cell meets its twin in a middle cell");
    }
    return quarters(2.0 * coveredFrom(length - SHORTEST, progress));
  }

  public int cellCover(
      final DoorStructure structure, final int column, final int row, final double progress) {
    return structure.isMiddleColumn(column)
        ? middleCoverAt(progress)
        : coverAt(structure.cellFromPocket(column, row), progress);
  }

  private double coveredFrom(final double fromPocket, final double progress) {
    return Math.max(0.0, Math.min(1.0, length - offset(progress) - fromPocket));
  }

  private static int quarters(final double covered) {
    return (int) Math.ceil(covered * FULL_COVER - ROUNDING);
  }

  private static double clampProgress(final double progress) {
    return Math.max(0.0, Math.min(1.0, progress));
  }
}
