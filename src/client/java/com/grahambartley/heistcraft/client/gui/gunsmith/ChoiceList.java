package com.grahambartley.heistcraft.client.gui.gunsmith;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import net.minecraft.util.math.MathHelper;

public final class ChoiceList {

  public static final int NONE = -1;
  private static final int TRAVEL = GunsmithLayout.SCROLL_TRACK - GunsmithLayout.SCROLLER_HEIGHT;

  private ChoiceList() {}

  public static int at(final double x, final double y, final int firstRow, final int choices) {
    final double across = x - GunsmithLayout.CHOICES.x();
    final double down = y - GunsmithLayout.CHOICES.y();
    if (across < 0
        || across >= GunsmithLayout.CHOICE_COLUMNS * GunsmithLayout.CHOICE_WIDTH
        || down < 0
        || down >= GunsmithLayout.CHOICE_ROWS * GunsmithLayout.CHOICE_HEIGHT) {
      return NONE;
    }
    final int row = firstRow + (int) (down / GunsmithLayout.CHOICE_HEIGHT);
    final int index =
        row * GunsmithLayout.CHOICE_COLUMNS + (int) (across / GunsmithLayout.CHOICE_WIDTH);
    return index < choices ? index : NONE;
  }

  public static boolean overPanel(final double x, final double y) {
    return x >= GunsmithLayout.CHOICES.x()
        && x < GunsmithLayout.SCROLLER.x() + GunsmithLayout.SCROLLER_WIDTH
        && inTrack(y);
  }

  public static boolean overScroller(final double x, final double y) {
    return x >= GunsmithLayout.SCROLLER.x()
        && x < GunsmithLayout.SCROLLER.x() + GunsmithLayout.SCROLLER_WIDTH
        && inTrack(y);
  }

  private static boolean inTrack(final double y) {
    return y >= GunsmithLayout.CHOICES.y()
        && y < GunsmithLayout.CHOICES.y() + GunsmithLayout.SCROLL_TRACK;
  }

  public static int hiddenRows(final int choices) {
    return Math.max(
        0, MathHelper.ceilDiv(choices, GunsmithLayout.CHOICE_COLUMNS) - GunsmithLayout.CHOICE_ROWS);
  }

  public static int clampRow(final int row, final int choices) {
    return MathHelper.clamp(row, 0, hiddenRows(choices));
  }

  public static int rowForDrag(final double y, final int choices) {
    final double along =
        (y - GunsmithLayout.SCROLLER.y() - GunsmithLayout.SCROLLER_HEIGHT / 2.0) / TRAVEL;
    return clampRow((int) Math.round(along * hiddenRows(choices)), choices);
  }

  public static int scrollerOffset(final int row, final int choices) {
    final int hidden = hiddenRows(choices);
    return hidden == 0 ? 0 : TRAVEL * row / hidden;
  }
}
