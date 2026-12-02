package com.grahambartley.heistcraft.client.gui;

public final class PaintingScroll {

  public static final int WIDTH = 512;
  public static final int HEIGHT = 256;

  private PaintingScroll() {}

  public static int u(final int tileX, final int originX) {
    return Math.floorMod(tileX - originX, WIDTH);
  }

  public static int v(final int tileY, final int originY) {
    return Math.floorMod(tileY - originY, HEIGHT);
  }
}
