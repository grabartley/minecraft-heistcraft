package com.grahambartley.heistcraft.client.gui;

public record SheetRegion(int x, int y, int width, int height) {

  public SheetRegion {
    if (x < 0 || y < 0) {
      throw new IllegalArgumentException("a region starts inside the sheet: " + x + "," + y);
    }
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException("a region covers pixels: " + width + "x" + height);
    }
  }

  public int right() {
    return x + width;
  }

  public int bottom() {
    return y + height;
  }

  public boolean overlaps(final SheetRegion other) {
    return x < other.right() && other.x < right() && y < other.bottom() && other.y < bottom();
  }
}
