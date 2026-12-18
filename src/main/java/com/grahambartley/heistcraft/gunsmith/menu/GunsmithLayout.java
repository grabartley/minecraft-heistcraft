package com.grahambartley.heistcraft.gunsmith.menu;

import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import java.util.Map;

public final class GunsmithLayout {

  public record Point(int x, int y) {}

  public static final int WIDTH = 176;
  public static final int HEIGHT = 210;
  public static final int SLOT = 18;
  public static final int TAB_WIDTH = 26;
  public static final int TAB_HEIGHT = 32;
  public static final int TAB_STEP = 27;
  public static final int TAB_TOP = -28;
  public static final int INVENTORY_LABEL_Y = 117;
  public static final int INVENTORY_X = 8;
  public static final int INVENTORY_Y = 128;
  public static final int HOTBAR_Y = 186;

  public static final Point GRID = new Point(30, 18);
  public static final Point ASSEMBLE_RESULT = new Point(124, 36);
  public static final Point PICKER = new Point(150, 18);
  public static final int PICKER_WIDTH = 16;
  public static final int PICKER_HEIGHT = 18;
  public static final int PICKER_ROWS = 4;

  public static final Point CASING = new Point(12, 18);
  public static final Point POWDER = new Point(12, 36);
  public static final Point BULLET = new Point(12, 54);
  public static final Point MODIFIER = new Point(40, 36);
  public static final Point LOAD_RESULT = new Point(80, 36);
  public static final Point MODE_BUTTON = new Point(34, 74);
  public static final int MODE_WIDTH = 46;
  public static final int MODE_HEIGHT = 16;
  public static final Point ROUNDS = new Point(134, 18);
  public static final Point MAGAZINE = new Point(134, 58);

  public static final Point GUN = new Point(10, 51);
  public static final Point PREVIEW_TOP_LEFT = new Point(60, 38);
  public static final Point PREVIEW_BOTTOM_RIGHT = new Point(116, 74);
  public static final int PREVIEW_TURN_TICKS = 80;
  public static final int HINT_WIDTH = 160;
  public static final Map<String, Point> MOD_SLOTS =
      Map.of(
          GunModSlots.OPTIC, new Point(80, 18),
          GunModSlots.FINISH, new Point(152, 18),
          GunModSlots.MUZZLE, new Point(38, 40),
          GunModSlots.BARREL, new Point(38, 62),
          GunModSlots.STOCK, new Point(124, 51),
          GunModSlots.UNDERBARREL, new Point(70, 78),
          GunModSlots.MAGAZINE, new Point(90, 78));

  private GunsmithLayout() {}

  public static boolean inPreview(final double x, final double y) {
    return x >= PREVIEW_TOP_LEFT.x()
        && x < PREVIEW_BOTTOM_RIGHT.x()
        && y >= PREVIEW_TOP_LEFT.y()
        && y < PREVIEW_BOTTOM_RIGHT.y();
  }

  public static int tabX(final GunsmithTab tab) {
    return tab.ordinal() * TAB_STEP;
  }
}
