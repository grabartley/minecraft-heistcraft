package com.grahambartley.heistcraft.gunsmith.menu;

public final class GunsmithLayout {

  public record Point(int x, int y) {}

  public static final int WIDTH = 176;
  public static final int HEIGHT = 166;
  public static final int SLOT = 18;
  public static final int INVENTORY_LABEL_Y = 73;
  public static final int INVENTORY_X = 8;
  public static final int INVENTORY_Y = 84;
  public static final int HOTBAR_Y = 142;

  public static final Point GRID = new Point(8, 17);
  public static final Point RESULT = new Point(97, 35);

  private GunsmithLayout() {}
}
