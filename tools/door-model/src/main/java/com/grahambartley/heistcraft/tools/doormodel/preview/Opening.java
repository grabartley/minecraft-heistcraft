package com.grahambartley.heistcraft.tools.doormodel.preview;

import com.grahambartley.heistcraft.leaf.DutchRows;

public enum Opening {
  CLOSED,
  OPEN,
  UPPER;

  public static final String UPPER_STYLE = "dutch_door";

  public boolean open(final int row, final int height) {
    return this == OPEN || (this == UPPER && row >= DutchRows.firstUpperRow(height));
  }
}
