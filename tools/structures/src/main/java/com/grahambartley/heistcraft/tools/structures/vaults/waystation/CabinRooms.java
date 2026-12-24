package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CabinRooms {

  static final String PLACE = "waystation";

  private CabinRooms() {}

  static void clerksCorner(final Template t, final WaystationPalette p) {
    final String wood = p.wood();
    t.fill(15, 2, 9, 15, 2, 11, of(p.planks()));
    t.fill(16, 2, 11, 17, 2, 11, of(p.planks()));
    t.set(15, 3, 9, "barrel");
    Furnishing.decor(t, 15, 3, 10, "coin_tray", "west");
    Furnishing.decor(t, 16, 3, 11, "ledger_stack", "north");
    t.set(17, 3, 11, of("candle", "candles", 2, "lit", "true"));
    Books.notice(t, 14, 3, 9, "west", wood, PLACE, "tolls", 3);
    t.set(16, 2, 10, of(p.slab(), "type", "bottom"));
    Books.loreLectern(t, 18, 2, 9, "south", PLACE, "clerk", "Clerk's Daybook", 2);
    t.set(19, 2, 9, "barrel");
    Furnishing.decor(t, 19, 4, 9, "key_rack", "south");
    Books.notice(t, 19, 4, 10, "west", wood, PLACE, "duty_day", 4);
    Books.notice(t, 19, 3, 10, "west", wood, PLACE, "duty_night", 4);
  }

  static void guardsTable(final Template t, final WaystationPalette p, final String variant) {
    t.fill(12, 2, 14, 14, 2, 15, of(p.slab(), "type", "top"));
    t.set(13, 3, 14, of("cake", "bites", variant.equals("a") ? 3 : 5));
    t.set(12, 3, 15, "flower_pot");
    t.set(14, 3, 15, "flower_pot");
    t.set(14, 3, 14, of("candle", "candles", 1, "lit", "false"));
    t.set(13, 2, 13, of(p.slab(), "type", "bottom"));
    t.set(15, 2, 13, of(p.slab(), "type", "bottom"));
    t.set(12, 2, 16, of(p.slab(), "type", "bottom"));
  }

  static void cellarHatch(final Template t) {
    for (final int z : new int[] {15, 16}) {
      t.set(
          7,
          4,
          z,
          of(
              "iron_trapdoor",
              "facing",
              "east",
              "half",
              "bottom",
              "open",
              "true",
              "powered",
              "false",
              "waterlogged",
              "false"));
    }
    t.set(7, 5, 15, of("chain", "axis", "y"));
  }

  static void guardBunks(final Template t) {
    for (final int z : new int[] {14, 16}) {
      t.set(17, 2, z, of("red_bed", "facing", "east", "part", "foot", "occupied", "false"));
      t.set(18, 2, z, of("red_bed", "facing", "east", "part", "head", "occupied", "false"));
    }
    VaultFixtures.box(t, 19, 2, 15, "west", "locker");
    VaultFixtures.box(t, 19, 2, 16, "west", "locker");
    t.set(19, 5, 16, of("lantern", "hanging", "true"));
    Books.loreLectern(t, 19, 2, 14, "west", PLACE, "letter", "Unsent Letter", 2);
  }
}
