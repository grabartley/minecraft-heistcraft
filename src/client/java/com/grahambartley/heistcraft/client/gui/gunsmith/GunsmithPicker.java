package com.grahambartley.heistcraft.client.gui.gunsmith;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;

public final class GunsmithPicker {

  private GunsmithPicker() {}

  public static boolean over(final double localX, final double localY) {
    return localX >= 0
        && localX < GunsmithLayout.PICKER_WIDTH
        && localY >= 0
        && localY < GunsmithLayout.PICKER_HEIGHT;
  }

  public static int row(final double localX, final double localY) {
    if (localX < 0
        || localX >= GunsmithLayout.PICKER_WIDTH
        || localY < 0
        || localY >= GunsmithLayout.PICKER_HEIGHT * GunsmithLayout.PICKER_ROWS) {
      return -1;
    }
    return (int) (localY / GunsmithLayout.PICKER_HEIGHT);
  }

  public static int clampScroll(final int scroll, final int matches) {
    return Math.max(0, Math.min(scroll, matches - GunsmithLayout.PICKER_ROWS));
  }
}
