package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Arrays;
import java.util.List;

final class HallRooms {

  private static final int[][] CALCITE = {
    {13, 4}, {14, 5}, {15, 4}, {16, 6}, {17, 5}, {14, 7}, {11, 7}
  };

  private HallRooms() {}

  static void inspectionFloor(final Template t, final CustomsPalette p, final String variant) {
    final boolean a = variant.equals("a");
    for (final int[] cell : CALCITE) {
      t.set(cell[0], 2, cell[1], "calcite");
    }
    t.fill(10, 3, 5, 11, 3, 6, of(p.slab(), "type", "top"));
    t.set(10, 4, 5, of("barrel", "facing", "up", "open", "true"));
    Furnishing.decor(t, 11, 4, 5, a ? "coin_tray" : "ledger_stack", "east");
    Furnishing.decor(t, 10, 4, 6, a ? "ledger_stack" : "coin_tray", "east");
    t.fill(18, 3, 4, 18, 4, 4, "barrel");
    t.set(18, 3, 5, "barrel");
    Books.notice(t, 17, 3, 5, "west", p.woodName(), "customs", "tagged", 3);
    t.fill(10, 3, 13, 10, 3, 15, of(p.stairs(), "facing", "west", "half", "bottom"));
    Books.notice(t, 18, 5, 12, "west", p.woodName(), "customs", "tide_morning", 4);
    Books.notice(t, 18, 5, 11, "west", p.woodName(), "customs", "tide_evening", 4);
  }

  static void netStore(final Template t, final CustomsPalette p) {
    t.fill(4, 3, 8, 8, 8, 8, p.wood());
    t.air(7, 3, 8, 7, 4, 8);
    Doors.door(t, 7, 3, 8, p.door(), "south");
    Furnishing.wallRack(
        t, 4, 8, 3, 4, "south", Arrays.asList("barrel", null, "decorated_pot"), p.log(), p.slab());
    t.fill(4, 5, 5, 4, 7, 7, "cobweb");
    t.fill(4, 7, 6, 8, 7, 6, of(p.log(), "axis", "x"));
    for (final int x : new int[] {5, 7}) {
      t.set(x, 6, 6, of("chain", "axis", "y"));
      t.set(x, 5, 6, of("dried_kelp_block"));
    }
  }

  static void harbourOffice(final Template t, final CustomsPalette p, final String variant) {
    t.fill(4, 9, 9, 8, 9, 16, p.wood());
    Furnishing.decor(t, 4, 5, 10, "key_rack", "east");
    Furnishing.onlyAir(t, 5, 3, 10, 7, 3, 12, "cyan_carpet");
    t.fill(5, 3, 14, 7, 3, 14, of(p.slab(), "type", "top"));
    t.set(6, 3, 15, of(p.stairs(), "facing", "south", "half", "bottom"));
    Furnishing.decor(t, 5, 4, 14, "ledger_stack", "south");
    t.set(7, 4, 14, of("candle", "candles", 2, "lit", "true"));
    Books.loreLectern(t, 8, 3, 15, "west", "customs", "harbour", "Harbour Master's Log");
    VaultFixtures.box(t, 4, 3, 15, "east", "locker");
    VaultFixtures.box(t, 4, 3, 16, "east", "locker");
    Books.notice(t, 4, 5, 12, "east", p.woodName(), "customs", "tide_chart", 4);
    Furnishing.banner(
        t,
        variant.equals("a") ? 8 : 4,
        6,
        16,
        "north",
        "black",
        List.of(
            new Furnishing.Pattern("rhombus", "yellow"), new Furnishing.Pattern("border", "gray")));
    Furnishing.coatStand(t, 8, 3, 9);
  }

  static void bondedStore(final Template t, final CustomsPalette p, final String variant) {
    final List<String> wares =
        variant.equals("a")
            ? List.of("barrel", "ledger_stack", "barrel")
            : List.of("ledger_stack", "barrel", "barrel");
    Furnishing.wallRack(t, 21, 26, 3, 4, "south", wares, p.log(), p.slab());
  }

  static void seizedCage(final Template t, final CustomsPalette p) {
    t.fill(22, 3, 14, 22, 7, 16, "iron_bars");
    t.fill(23, 3, 14, 26, 7, 14, "iron_bars");
    t.air(22, 3, 15, 22, 4, 15);
    Doors.door(t, 22, 3, 15, p.door(), "east");
    t.fill(23, 3, 16, 26, 3, 16, "barrel");
    t.fill(25, 3, 15, 26, 3, 15, "barrel");
    t.set(26, 4, 16, "barrel");
    t.set(25, 4, 16, "barrel");
    Books.notice(t, 24, 3, 15, "north", p.woodName(), "customs", "seized", 3);
    Books.loreLectern(t, 21, 3, 16, "east", "customs", "seizures", "Seizure Register");
  }
}
