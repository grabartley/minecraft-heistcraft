package com.grahambartley.moredoors.structure;

public final class DoorLeafSplit {

  public static final int NARROWEST_SPLITTABLE_WIDTH = 2;

  private DoorLeafSplit() {}

  public static int leftLeafWidth(final int width, final boolean splitting) {
    if (!splitting || width < NARROWEST_SPLITTABLE_WIDTH || width % 2 != 0) {
      return width;
    }
    return width / 2;
  }

  public static boolean isDouble(final int width, final int leftLeafWidth) {
    return leftLeafWidth > 0 && leftLeafWidth < width;
  }
}
