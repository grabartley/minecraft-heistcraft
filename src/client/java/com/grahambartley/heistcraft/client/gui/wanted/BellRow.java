package com.grahambartley.heistcraft.client.gui.wanted;

record BellRow(int left, int top) {

  static final int SIZE = 9;
  static final int STEP = SIZE + 1;

  private static final int HOTBAR_HALF = 91;
  private static final int GAP = 6;
  private static final int ABOVE_BOTTOM = 16;
  private static final int ABOVE_OFF_HAND = 35;

  static BellRow of(
      final int width,
      final int height,
      final int bells,
      final boolean onRight,
      final boolean offHandShown) {
    final int out = HOTBAR_HALF + GAP;
    final int across = bells * STEP - 1;
    return new BellRow(
        width / 2 + (onRight ? out : -out - across),
        height - (offHandShown ? ABOVE_OFF_HAND : ABOVE_BOTTOM));
  }

  static int heightOnRight(final int bells, final boolean onRight, final boolean offHandShown) {
    return bells > 0 && onRight && !offHandShown ? ABOVE_BOTTOM : 0;
  }

  int leftOf(final int bell) {
    return left + bell * STEP;
  }
}
