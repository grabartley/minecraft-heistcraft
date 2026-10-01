package com.grahambartley.moredoors.structure;

public final class DutchDoorParts {

  private DutchDoorParts() {}

  public static int upperRows(final int height) {
    if (height < 2) {
      throw new IllegalArgumentException("A Dutch door is at least two blocks tall");
    }
    return Math.max(1, height / 2);
  }

  public static int firstUpperRow(final int height) {
    return height - upperRows(height);
  }

  public static boolean isUpper(final int row, final int height) {
    return row >= firstUpperRow(height);
  }
}
