package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.DECK;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.ROOF;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.x;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.z;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;

final class GatehouseInterior {

  private GatehouseInterior() {}

  static Map<String, Object> standingOrder() {
    return Books.writtenBook(
        "The Standing Order", "The Auditor", Books.ledgerPages("treasury", 1, 2));
  }

  static void build(final Template t, final String variant) {
    partitions(t, variant);
    barracks(t);
    AuditHall.build(t, DECK, ROOF, variant);
    Garrison.build(t, DECK, variant);
    TributeHall.build(t, DECK, variant);
  }

  private static void partitions(final Template t, final String variant) {
    final String pillar =
        variant.equals("a") ? "chiseled_polished_blackstone" : TreasuryLayout.BRICKS;
    for (final int px : new int[] {7, 13, 19}) {
      for (final int pz : new int[] {8, 18}) {
        t.fill(x(px), DECK + 1, z(pz), x(px), ROOF - 1, z(pz), pillar);
      }
    }
    t.fill(x(3), DECK + 1, z(7), x(25), ROOF - 1, z(7), TreasuryLayout.BRICKS);
    t.fill(x(3), DECK + 1, z(19), x(25), ROOF - 1, z(19), TreasuryLayout.BRICKS);
    for (final int pz : new int[] {7, 19}) {
      for (final int px : new int[] {5, 21}) {
        t.air(x(px), DECK + 1, z(pz), x(px + 1), DECK + 3, z(pz));
      }
    }
    t.fill(x(5), DECK + 4, z(7), x(6), DECK + 4, z(7), "gilded_blackstone");
    t.fill(x(21), DECK + 4, z(19), x(22), DECK + 4, z(19), "gilded_blackstone");
    t.air(x(13), DECK + 1, z(19), x(15), DECK + 5, z(19));
    for (final int px : new int[] {5, 6, 21, 22}) {
      for (int y = DECK + 1; y < DECK + 4; y++) {
        VaultFixtures.shutter(t, x(px), y, z(7), "north");
      }
    }
  }

  private static void barracks(final Template t) {
    VaultFixtures.marker(t, x(8), DECK + 1, z(4), "barracks");
    VaultFixtures.marker(t, x(20), DECK + 1, z(4), "barracks");
    t.fill(
        x(10),
        DECK + 1,
        z(2),
        x(18),
        DECK + 1,
        z(2),
        of("polished_blackstone_slab", "type", "top"));
    Books.lectern(t, x(14), DECK + 1, z(3), "south", standingOrder());
    Furnishing.decor(t, x(11), DECK + 2, z(2), "ledger_stack", "south");
    Furnishing.decor(t, x(17), DECK + 2, z(2), "ledger_stack", "south");
  }
}
