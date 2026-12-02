package com.grahambartley.heistcraft.client.gui;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockMetal;
import net.minecraft.util.Identifier;

public enum LockpickingSheet {
  PANEL(0, 0, 176, 166),
  PICK(176, 64, 32, 64),
  PICK_BROKEN_TIP(208, 64, 32, 32),
  PICK_BROKEN_STUB(208, 96, 32, 32),
  WRENCH_SLACK(176, 128, 40, 48),
  WRENCH_APPLIED(216, 128, 40, 48),
  TOLERANCE_TRACK(0, 168, 152, 10),
  TOLERANCE_FILL(0, 184, 152, 10),
  GOLD_FRAME(64, 200, 32, 24),
  COPPER_FRAME(0, 200, 32, 24),
  IRON_FRAME(32, 200, 32, 24),
  DIAMOND_FRAME(96, 200, 32, 24),
  NETHERITE_FRAME(128, 200, 32, 24),
  OPENED(24, 224, 24, 24),
  FAILED(48, 224, 24, 24);

  public static final Identifier TEXTURE =
      Identifier.of(HeistCraft.MOD_ID, "textures/gui/lockpicking.png");
  public static final int SHEET_SIZE = 256;

  private final SheetRegion region;

  LockpickingSheet(final int x, final int y, final int width, final int height) {
    this.region = new SheetRegion(x, y, width, height);
  }

  public SheetRegion region() {
    return region;
  }

  public static LockpickingSheet frameFor(final LockMetal metal) {
    return switch (metal) {
      case GOLD -> GOLD_FRAME;
      case COPPER -> COPPER_FRAME;
      case IRON -> IRON_FRAME;
      case DIAMOND -> DIAMOND_FRAME;
      case NETHERITE -> NETHERITE_FRAME;
    };
  }
}
