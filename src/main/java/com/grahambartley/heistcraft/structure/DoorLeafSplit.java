package com.grahambartley.heistcraft.structure;

public final class DoorLeafSplit {

  private DoorLeafSplit() {}

  public static int leftLeafWidth(final int width, final boolean splitting) {
    if (!splitting || width % 2 != 0) {
      return width;
    }
    return width / 2;
  }

  public static boolean isDouble(final int width, final int leftLeafWidth) {
    return leftLeafWidth > 0 && leftLeafWidth < width;
  }
}
