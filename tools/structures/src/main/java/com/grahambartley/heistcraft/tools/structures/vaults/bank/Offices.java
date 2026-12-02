package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Offices {

  private Offices() {}

  static void countingRoom(final Template t, final BankPalette p, final String variant) {
    final String wood = p.staff();
    BackOfHouse.table(t, 22, 9, 9, 25, 10, wood);
    Furnishing.decor(t, 22, 10, 9, "coin_tray", "south");
    Furnishing.decor(t, 23, 10, 10, "coin_tray", "south");
    Furnishing.decor(t, 25, 10, 9, "ledger_stack", "south");
    t.set(
        25,
        9,
        11,
        of(wood + "_stairs", "facing", variant.equals("a") ? "west" : "north", "half", "bottom"));
    Furnishing.decor(t, 26, 11, 9, "key_rack", "west");
    t.set(23, 12, 9, of("lantern", "hanging", "true"));
  }

  static void managersOffice(final Template t, final BankPalette p, final String variant) {
    t.fill(16, 7, 14, 18, 8, 14, p.trim());
    t.fill(16, 9, 14, 18, 11, 14, of("glass_pane"));
    Furnishing.onlyAir(t, 15, 9, 8, 18, 9, 12, p.rug());
    BackOfHouse.table(t, 15, 9, 10, 17, 10, "dark_oak");
    Furnishing.decor(t, 15, 10, 10, "ledger_stack", "north");
    Furnishing.decor(t, 17, 10, 10, "coin_tray", "north");
    t.set(16, 9, 11, of("dark_oak_stairs", "facing", "north", "half", "bottom"));
    t.set(14, 9, 5, "bookshelf");
    t.set(15, 9, 5, "bookshelf");
    t.set(19, 9, 13, "flower_pot");
    t.set(
        18,
        9,
        variant.equals("a") ? 7 : 8,
        of("dark_oak_stairs", "facing", "west", "half", "bottom"));
    t.set(16, 12, 8, of("lantern", "hanging", "true"));
    Books.loreLectern(t, 19, 9, 11, "west", "bank", "manager", "Manager's Memo");
  }

  static void recordsRoom(final Template t) {
    t.fill(8, 9, 11, 12, 11, 11, "bookshelf");
    t.fill(5, 9, 5, 5, 11, 10, "bookshelf");
    t.set(10, 10, 11, "chiseled_bookshelf");
    t.set(5, 10, 7, "chiseled_bookshelf");
    for (final int[] shelf : new int[][] {{5, 12}, {9, 13}}) {
      t.set(shelf[0], 9, shelf[1], "barrel");
      Furnishing.decor(t, shelf[0], 10, shelf[1], "ledger_stack", "south");
    }
    t.set(7, 12, 12, of("lantern", "hanging", "true"));
    Books.loreLectern(t, 7, 9, 5, "south", "bank", "register", "Transfer Register");
  }
}
