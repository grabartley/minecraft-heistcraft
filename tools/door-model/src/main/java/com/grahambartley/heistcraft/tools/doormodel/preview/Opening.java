package com.grahambartley.heistcraft.tools.doormodel.preview;

public enum Opening {
  CLOSED,
  OPEN,
  UPPER;

  public static int upperFrom(final int height) {
    return height - Math.max(1, height / 2);
  }

  public boolean open(final int row, final int height) {
    return this == OPEN || (this == UPPER && row >= upperFrom(height));
  }
}
