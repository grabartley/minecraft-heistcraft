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

  public static final Point CHOICES = new Point(123, 16);
  public static final int CHOICE_WIDTH = 16;
  public static final int CHOICE_HEIGHT = 18;
  public static final int CHOICE_COLUMNS = 2;
  public static final int CHOICE_ROWS = 3;
  public static final Point SCROLLER = new Point(156, 16);
  public static final int SCROLLER_WIDTH = 12;
  public static final int SCROLLER_HEIGHT = 15;
  public static final int SCROLL_TRACK = CHOICE_ROWS * CHOICE_HEIGHT;

  private GunsmithLayout() {}
}
