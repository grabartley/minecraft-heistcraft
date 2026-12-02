package com.grahambartley.heistcraft.structure;

import java.util.List;

public record LeafBand(int firstRow, int rows) {

  public LeafBand {
    if (firstRow < 0 || rows < 1) {
      throw new IllegalArgumentException("A leaf band covers at least one row of the door");
    }
  }

  public static LeafBand whole(final DoorStructure structure) {
    return new LeafBand(0, structure.height());
  }

  public static int indexOf(final List<LeafBand> bands, final int row) {
    for (int index = 0; index < bands.size(); index++) {
      if (bands.get(index).contains(row)) {
        return index;
      }
    }
    throw new IllegalArgumentException("Row " + row + " is in no leaf band");
  }

  public boolean contains(final int row) {
    return row >= firstRow && row < firstRow + rows;
  }
}
