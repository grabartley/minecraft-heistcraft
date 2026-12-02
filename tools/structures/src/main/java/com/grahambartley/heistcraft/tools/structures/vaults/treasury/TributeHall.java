package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.x;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.z;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.ArrayList;
import java.util.List;

final class TributeHall {

  static final List<String> WARES =
      List.of("coin_tray", "barrel", "ledger_stack", "coin_tray", "decorated_pot");

  private TributeHall() {}

  static void build(final Template t, final int deck, final String variant) {
    Furnishing.wallRack(t, x(8), x(12), deck + 1, z(24), "north", WARES);
    Furnishing.wallRack(t, x(16), x(20), deck + 1, z(24), "north", WARES.subList(1, WARES.size()));
    Furnishing.wallRack(t, x(7), x(11), deck + 1, z(20), "south", rotated(2));
    Furnishing.wallRack(t, x(17), x(21), deck + 1, z(20), "south", WARES.reversed());
    OrderBanner.hang(t, x(10), deck + 7, z(20), "south");
    OrderBanner.hang(t, x(18), deck + 7, z(20), "south");
    t.set(x(14), deck + 5, z(23), TreasuryLayout.HANGING_LANTERN);
    t.fill(x(14), deck + 6, z(23), x(14), TreasuryLayout.Y_TOP, z(23), TreasuryLayout.CHAIN);
    t.set(variant.equals("a") ? x(11) : x(17), deck + 1, z(23), "barrel");
    Books.loreLectern(t, x(21), deck + 1, z(22), "west", "treasury", "tribute", "Tribute Roll");
  }

  static List<String> rotated(final int by) {
    final List<String> out = new ArrayList<>(WARES.subList(by, WARES.size()));
    out.addAll(WARES.subList(0, by));
    return out;
  }
}
