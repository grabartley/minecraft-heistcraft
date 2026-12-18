package com.grahambartley.heistcraft.client.gui.blueprint;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.client.gui.SheetRegion;
import com.grahambartley.heistcraft.plan.RoomMarkKind;
import net.minecraft.util.Identifier;

public enum BlueprintSheet {
  DOOR(0, 0),
  BOX(8, 0),
  GUARD_POST(16, 0),
  BELL_PULL(24, 0),
  TRIPWIRE(32, 0),
  PATROL_STOP(40, 0);

  public static final Identifier TEXTURE =
      Identifier.of(HeistCraft.MOD_ID, "textures/gui/blueprint/marks.png");
  public static final Identifier PAPER =
      Identifier.of(HeistCraft.MOD_ID, "textures/gui/blueprint/sheet.png");
  public static final int ICON = 8;
  public static final int SHEET_WIDTH = 64;
  public static final int SHEET_HEIGHT = 8;

  private final SheetRegion region;

  BlueprintSheet(final int x, final int y) {
    this.region = new SheetRegion(x, y, ICON, ICON);
  }

  public SheetRegion region() {
    return region;
  }

  public static BlueprintSheet of(final RoomMarkKind kind) {
    return switch (kind) {
      case DOOR -> DOOR;
      case BOX -> BOX;
      case GUARD_POST -> GUARD_POST;
      case BELL_PULL -> BELL_PULL;
      case TRIPWIRE -> TRIPWIRE;
    };
  }
}
