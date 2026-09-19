package com.grahambartley.moredoors.client.gui;

import com.grahambartley.moredoors.MoreDoors;
import java.util.List;
import net.minecraft.util.Identifier;

public final class LockpickingSheet {

  public static final Identifier TEXTURE =
      Identifier.of(MoreDoors.MOD_ID, "textures/gui/lockpicking.png");
  public static final String RESOURCE_PATH =
      "/assets/" + TEXTURE.getNamespace() + "/" + TEXTURE.getPath();
  public static final int SHEET_SIZE = 256;

  public static final SheetRegion PANEL = new SheetRegion(0, 0, 176, 166);
  public static final SheetRegion KEYWAY = new SheetRegion(176, 0, 64, 64);
  public static final SheetRegion PIN_UP = new SheetRegion(240, 0, 8, 16);
  public static final SheetRegion PIN_SET = new SheetRegion(248, 0, 8, 16);
  public static final SheetRegion PICK = new SheetRegion(176, 64, 32, 64);
  public static final SheetRegion PICK_BROKEN = new SheetRegion(208, 64, 32, 64);
  public static final SheetRegion WRENCH_SLACK = new SheetRegion(176, 128, 40, 48);
  public static final SheetRegion WRENCH_APPLIED = new SheetRegion(216, 128, 40, 48);
  public static final SheetRegion TOLERANCE_TRACK = new SheetRegion(0, 168, 152, 10);
  public static final SheetRegion TOLERANCE_FILL = new SheetRegion(0, 184, 152, 10);
  public static final SheetRegion COPPER_FRAME = new SheetRegion(0, 200, 32, 24);
  public static final SheetRegion IRON_FRAME = new SheetRegion(32, 200, 32, 24);
  public static final SheetRegion GOLD_FRAME = new SheetRegion(64, 200, 32, 24);
  public static final SheetRegion DIAMOND_FRAME = new SheetRegion(96, 200, 32, 24);
  public static final SheetRegion NETHERITE_FRAME = new SheetRegion(128, 200, 32, 24);
  public static final SheetRegion BINDING = new SheetRegion(0, 224, 24, 24);
  public static final SheetRegion SET = new SheetRegion(24, 224, 24, 24);
  public static final SheetRegion FAILED = new SheetRegion(48, 224, 24, 24);

  public static final List<SheetRegion> REGIONS =
      List.of(
          PANEL,
          KEYWAY,
          PIN_UP,
          PIN_SET,
          PICK,
          PICK_BROKEN,
          WRENCH_SLACK,
          WRENCH_APPLIED,
          TOLERANCE_TRACK,
          TOLERANCE_FILL,
          COPPER_FRAME,
          IRON_FRAME,
          GOLD_FRAME,
          DIAMOND_FRAME,
          NETHERITE_FRAME,
          BINDING,
          SET,
          FAILED);

  private LockpickingSheet() {}
}
