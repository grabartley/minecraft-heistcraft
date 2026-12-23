package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.DECK;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HZ1;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.ROOF;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.x;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.y;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.z;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class GatehouseFittings {

  private GatehouseFittings() {}

  static void build(final Template t) {
    lights(t);
    bell(t);
    posts(t);
    t.air(x(13), DECK + 1, HZ1, x(15), DECK + 4, HZ1);
    t.fill(x(12), DECK + 5, HZ1, x(16), DECK + 5, HZ1, "gilded_blackstone");
  }

  private static void lights(final Template t) {
    for (final int px : new int[] {10, 16}) {
      t.fill(x(px), y(18), z(13), x(px), ROOF - 1, z(13), TreasuryLayout.CHAIN);
      t.set(x(px), y(17), z(13), TreasuryLayout.HANGING_LANTERN);
    }
    for (final int px : new int[] {4, 24}) {
      VaultFixtures.lamp(t, x(px), y(14), z(13));
      t.fill(x(px), y(15), z(13), x(px), ROOF - 1, z(13), TreasuryLayout.CHAIN);
    }
    VaultFixtures.highLamp(t, x(13), ROOF - 1, z(13));
  }

  private static void bell(final Template t) {
    VaultFixtures.bell(t, x(13), y(17), z(13), "east", "ceiling");
    t.fill(x(13), y(18), z(13), x(13), y(20), z(13), TreasuryLayout.CHAIN);
    VaultFixtures.bellPull(t, new Pos(x(13), y(17), z(13)), x(13), DECK + 2, z(8) + 1, "south");
  }

  private static void posts(final Template t) {
    VaultFixtures.marker(t, x(8), DECK + 1, z(12), "turnkey_post");
    VaultFixtures.marker(t, x(20), DECK + 1, z(14), "turnkey_post");
    VaultFixtures.marker(t, x(14), DECK + 1, z(10), "turnkey_post");
    VaultFixtures.marker(t, x(14), DECK + 1, z(16), "bailiff_post");
    VaultFixtures.marker(t, x(10), DECK + 1, z(16), "bailiff_post");
    VaultFixtures.marker(t, x(14), DECK + 1, z(12), "bellringer_post");
    VaultFixtures.marker(t, x(4), DECK + 1, z(13), "route");
    VaultFixtures.marker(t, x(24), DECK + 1, z(13), "route");
    VaultFixtures.marker(t, x(10), DECK + 1, z(22), "route");
    VaultFixtures.marker(t, x(18), DECK + 1, z(22), "route");
    VaultFixtures.marker(t, x(4), DECK + 1, z(12), "entrance");
    VaultFixtures.marker(t, x(24), DECK + 1, z(12), "main_way");
    VaultFixtures.box(t, x(3), DECK + 1, z(15), "east", "rescue");
    VaultFixtures.marker(t, x(14), DECK + 1, z(22), "way_out");
  }
}
