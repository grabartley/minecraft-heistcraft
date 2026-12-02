package com.grahambartley.heistcraft.client.gui;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockMetal;
import net.minecraft.util.Identifier;

public enum LockFaceSheet {
  FACE(0, 0, 96, 96),
  PLUG(96, 0, 56, 56);

  public static final Identifier TEXTURE =
      Identifier.of(HeistCraft.MOD_ID, "textures/gui/lockpicking_lock.png");
  public static final int SHEET_SIZE = 256;

  private final SheetRegion region;

  LockFaceSheet(final int x, final int y, final int width, final int height) {
    this.region = new SheetRegion(x, y, width, height);
  }

  public SheetRegion region() {
    return region;
  }

  public static int tintOf(final LockMetal metal) {
    return switch (metal) {
      case GOLD -> 0xF2C02E;
      case COPPER -> 0xD98A58;
      case IRON -> 0xD6D8DC;
      case DIAMOND -> 0x5FE0D8;
      case NETHERITE -> 0x4A4348;
    };
  }
}
