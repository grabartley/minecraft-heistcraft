package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.x;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.z;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Garrison {

  private Garrison() {}

  static void build(final Template t, final int deck, final String variant) {
    final String bench = of("polished_blackstone_stairs", "facing", "south", "half", "bottom");
    for (int xx = x(9); xx < x(13); xx++) {
      t.set(xx, deck + 1, z(6), bench);
    }
    for (int xx = x(15); xx < x(19); xx++) {
      t.set(xx, deck + 1, z(6), bench);
    }
    Furnishing.decor(t, x(14), deck + 3, z(6), "key_rack", "north");
    VaultFixtures.box(t, x(8), deck + 1, z(3), "north", "locker");
    VaultFixtures.box(t, x(9), deck + 1, z(3), "north", "locker");
    t.set(x(9), deck + 1, z(4), "smithing_table");
    VaultFixtures.box(t, x(19), deck + 1, z(3), "north", "locker");
    VaultFixtures.box(t, x(20), deck + 1, z(3), "north", "locker");
    t.set(variant.equals("a") ? x(19) : x(18), deck + 1, z(4), of("anvil", "facing", "east"));
    t.set(x(14), deck + 4, z(4), TreasuryLayout.HANGING_LANTERN);
    t.fill(x(14), deck + 5, z(4), x(14), TreasuryLayout.Y_TOP, z(4), TreasuryLayout.CHAIN);
  }
}
