package com.grahambartley.heistcraft.leaf;

public final class FlapColumn {

  private FlapColumn() {}

  public static int of(final int width, final boolean columnsRunRightward) {
    if (width < 1) {
      throw new IllegalArgumentException("A door is at least one block wide");
    }
    if (width % 2 == 1) {
      return width / 2;
    }
    return columnsRunRightward ? width / 2 - 1 : width / 2;
  }
}
