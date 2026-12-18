package com.grahambartley.heistcraft.client.render;

import net.minecraft.util.math.Direction;

public record CellCut(
    double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {

  public static final CellCut WHOLE = new CellCut(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
  private static final int QUARTER = 90;
  private static final int TURNS = 4;

  public CellCut {
    if (minX < 0.0 || minY < 0.0 || minZ < 0.0 || maxX > 1.0 || maxY > 1.0 || maxZ > 1.0) {
      throw new IllegalArgumentException("A cut of a cell has to stay inside the cell");
    }
    if (minX >= maxX || minY >= maxY || minZ >= maxZ) {
      throw new IllegalArgumentException("A cut of a cell has to keep something");
    }
  }

  public static CellCut rows(final double low, final double high) {
    return WHOLE.along(Direction.Axis.Y, low, high);
  }

  public CellCut along(final Direction.Axis axis, final double from, final double to) {
    return switch (axis) {
      case X -> new CellCut(from, minY, minZ, to, maxY, maxZ);
      case Y -> new CellCut(minX, from, minZ, maxX, to, maxZ);
      case Z -> new CellCut(minX, minY, from, maxX, maxY, to);
    };
  }

  public CellCut inModelTurned(final int degrees) {
    CellCut cut = this;
    for (int i = Math.floorMod(degrees / QUARTER, TURNS); i > 0; i--) {
      cut = new CellCut(cut.minZ, cut.minY, 1.0 - cut.maxX, cut.maxZ, cut.maxY, 1.0 - cut.minX);
    }
    return cut;
  }

  public double min(final Direction.Axis axis) {
    return axis.choose(minX, minY, minZ);
  }

  public double max(final Direction.Axis axis) {
    return axis.choose(maxX, maxY, maxZ);
  }

  public boolean isWhole() {
    return equals(WHOLE);
  }
}
