package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.leaf.DutchRows;
import java.util.List;

public final class DutchDoorParts {

  private DutchDoorParts() {}

  public static boolean isUpper(final int row, final int height) {
    return row >= DutchRows.firstUpperRow(height);
  }

  public static List<LeafBand> bands(final int height) {
    final int firstUpper = DutchRows.firstUpperRow(height);
    return List.of(new LeafBand(0, firstUpper), new LeafBand(firstUpper, height - firstUpper));
  }
}
