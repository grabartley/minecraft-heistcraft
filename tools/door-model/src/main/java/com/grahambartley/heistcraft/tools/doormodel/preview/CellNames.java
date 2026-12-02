package com.grahambartley.heistcraft.tools.doormodel.preview;

public final class CellNames {

  private CellNames() {}

  public static String column(final int local, final int width) {
    if (width == 1) {
      return "only";
    }
    return local == 0 ? "first" : local == width - 1 ? "last" : "inner";
  }

  public static String segment(final int row, final int height) {
    return row == 0 ? "bottom" : row == height - 1 ? "top" : "middle";
  }
}
