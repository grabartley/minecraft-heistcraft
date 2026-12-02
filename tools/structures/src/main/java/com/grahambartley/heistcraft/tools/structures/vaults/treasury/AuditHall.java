package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.x;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.z;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Arrays;
import java.util.List;

final class AuditHall {

  private AuditHall() {}

  static void build(final Template t, final int deck, final int roof, final String variant) {
    for (int xx = x(3); xx < x(26); xx++) {
      for (final int zz : new int[] {z(11), z(15)}) {
        t.set(xx, deck, zz, xx % 3 == 0 ? "gilded_blackstone" : of("polished_basalt", "axis", "x"));
      }
    }
    Furnishing.onlyAir(t, x(3), deck + 1, z(12), x(25), deck + 1, z(14), "black_carpet");
    for (final int px : new int[] {10, 16}) {
      for (final int pz : new int[] {8, 18}) {
        t.fill(x(px), deck + 1, z(pz), x(px), roof - 1, z(pz), of("polished_basalt", "axis", "y"));
      }
    }
    for (final int bx : new int[] {5, 22}) {
      OrderBanner.hang(t, x(bx), deck + 7, z(8), "south");
      OrderBanner.hang(t, x(bx), deck + 7, z(18), "north");
    }
    desk(t, x(8), x(9), deck + 1, z(8), z(9), "ledger_stack", "coin_tray");
    desk(t, x(11), x(12), deck + 1, z(8), z(9), "coin_tray", "ledger_stack");
    desk(t, x(14), x(15), deck + 1, z(8), z(9), "ledger_stack", null);
    desk(t, x(17), x(18), deck + 1, z(8), z(9), "coin_tray", "ledger_stack");
    desk(t, x(8), x(9), deck + 1, z(18), z(17), "ledger_stack", "ledger_stack");
    desk(t, x(17), x(18), deck + 1, z(18), z(17), "coin_tray", null);
    final boolean a = variant.equals("a");
    chainOfOffice(t, a ? x(7) : x(19), z(13), TreasuryLayout.Y_OFFICE, roof);
    chainOfOffice(t, a ? x(19) : x(7), z(13), TreasuryLayout.Y_OFFICE + 2, roof);
    Books.loreLectern(t, x(22), deck + 1, z(9), "west", "treasury", "hall", "Rules of the Hall");
    Books.loreLectern(t, x(6), deck + 1, z(9), "east", "treasury", "throne", "The Last Page");
  }

  static void chainOfOffice(
      final Template t, final int px, final int pz, final int y0, final int roof) {
    t.fill(px, y0 + 1, pz, px, roof - 1, pz, TreasuryLayout.CHAIN);
    t.set(px, y0, pz, "gilded_blackstone");
    for (final int dx : new int[] {1, -1}) {
      t.set(px + dx, y0, pz, "polished_blackstone_wall");
      t.set(px + dx, y0 - 1, pz, TreasuryLayout.HANGING_LANTERN);
    }
  }

  static void desk(
      final Template t,
      final int x0,
      final int x1,
      final int y,
      final int deskZ,
      final int stoolZ,
      final String... wares) {
    final List<String> cycle = Arrays.asList(wares);
    final String facing = stoolZ > deskZ ? "south" : "north";
    t.fill(x0, y, deskZ, x1, y, deskZ, of("polished_blackstone_slab", "type", "top"));
    for (int i = 0, xx = x0; xx <= x1; i++, xx++) {
      final String ware = cycle.get(i % cycle.size());
      if (ware != null && !ware.isEmpty()) {
        Furnishing.decor(t, xx, y + 1, deskZ, ware, facing);
      }
      if (i % 2 == 0) {
        t.set(
            xx + (i % 4 == 2 ? 1 : 0),
            y,
            stoolZ,
            of("polished_blackstone_stairs", "facing", facing, "half", "bottom"));
      }
    }
  }
}
