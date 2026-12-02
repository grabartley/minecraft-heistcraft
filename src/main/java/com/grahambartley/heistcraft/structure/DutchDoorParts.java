package com.grahambartley.heistcraft.structure;

import java.util.List;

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

  public static List<LeafBand> bands(final int height) {
    final int firstUpper = firstUpperRow(height);
    return List.of(new LeafBand(0, firstUpper), new LeafBand(firstUpper, height - firstUpper));
  }
}
