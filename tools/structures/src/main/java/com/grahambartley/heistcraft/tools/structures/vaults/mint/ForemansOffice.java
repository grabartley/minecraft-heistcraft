package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class ForemansOffice {

  static final int FLOOR = 8;
  private static final String PLANKS = "spruce_planks";

  private ForemansOffice() {}

  static void build(final Template t, final int h, final String variant) {
    final int y = FLOOR;
    t.fill(29, y, 1, 37, y, 7, PLANKS);
    t.fill(29, y + 5, 1, 37, y + 5, 7, PLANKS);
    t.fill(29, y + 1, 1, 29, y + 4, 7, PLANKS);
    t.fill(37, y + 1, 1, 37, y + 4, 7, PLANKS);
    t.fill(30, y + 1, 7, 36, y + 4, 7, PLANKS);
    for (final int x : new int[] {29, 37}) {
      t.fill(x, 2, 6, x, h - 2, 6, "polished_blackstone_bricks");
    }
    for (final int[] pane : new int[][] {{30, 31}, {35, 36}}) {
      t.fill(pane[0], y + 2, 7, pane[1], y + 3, 7, of("glass_pane"));
    }
    Doors.door(t, 33, y + 1, 7, "spruce_door", "south");
    Furnishing.onlyAir(t, 31, y + 1, 3, 35, y + 1, 5, "brown_carpet");
    t.fill(32, y + 1, 3, 34, y + 1, 3, of("dark_oak_slab", "type", "top"));
    Furnishing.decor(t, 32, y + 2, 3, "ledger_stack", "south");
    Furnishing.decor(t, 34, y + 2, 3, "coin_tray", "south");
    t.set(
        33,
        y + 1,
        2,
        of("dark_oak_stairs", "facing", variant.equals("a") ? "north" : "west", "half", "bottom"));
    t.fill(35, y + 1, 1, 36, y + 2, 1, "bookshelf");
    t.set(36, y + 2, 1, "chiseled_bookshelf");
    t.set(30, y + 1, 1, "barrel");
    Furnishing.decor(t, 30, y + 2, 1, "ledger_stack", "south");
    Furnishing.decor(t, 32, y + 3, 1, "key_rack", "south");
    t.set(33, y + 4, 4, of("lantern", "hanging", "true"));
    Books.loreLectern(t, 36, y + 1, 5, "west", "mint", "foreman", "Foreman's Daybook");
  }
}
