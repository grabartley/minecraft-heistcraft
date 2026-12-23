package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.customs.HallShell.Z0;
import static com.grahambartley.heistcraft.tools.structures.vaults.customs.HallShell.Z1;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;

final class CustomsHall {

  static final Map<String, Object> TAX =
      Books.writtenBook("Tide Book", Books.LORE_AUTHOR, Books.ledgerPages("customs", 1, 2));
  static final String ROOF_VOID_REASON =
      "a void in the roof between two beams, never meant to be entered";
  static final String OVERHANG_REASON = "the ridge end of the roof overhangs like an eave";

  private CustomsHall() {}

  static Template build(final String group, final String variant) {
    final CustomsPalette p = CustomsPalette.GROUPS.get(group);
    final Template t =
        new Template("vault/customs_house/" + group + "/hall_" + variant, 31, 22, 21);
    HallShell.walls(t, p, variant);
    HallShell.roof(t, p, variant);
    HallShell.frontDoors(t, p);
    HallShell.pierShutters(t, p);
    HallRooms.inspectionFloor(t, p, variant);
    counter(t, p);
    HallRooms.netStore(t, p);
    HallRooms.harbourOffice(t, p, variant);
    t.fill(19, 3, Z0 + 1, 19, 8, Z1 - 1, p.wood());
    t.air(19, 3, 5, 19, 5, 6);
    t.air(19, 3, 14, 19, 5, 15);
    HallRooms.bondedStore(t, p, variant);
    HallRooms.seizedCage(t, p);
    t.fill(13, 2, 0, 17, 2, 2, p.base());
    t.fill(13, 0, 0, 17, 1, 2, p.base());
    t.air(20, 0, 7, 26, 2, 13);
    Stairs.spiral(t, 20, 7, 2, 1, "stone_brick_stairs", p.base());
    bellTower(t, p);
    exemptions(t);
    fixtures(t);
    HallShell.pierJigsaw(t, p);
    t.fill(22, 0, 9, 24, 2, 11, p.base());
    return Plinth.raise(t, p);
  }

  private static void counter(final Template t, final CustomsPalette p) {
    t.fill(10, 3, 9, 18, 3, 9, of(p.slab(), "type", "top"));
    t.fill(10, 4, 9, 13, 5, 9, "iron_bars");
    t.fill(16, 4, 9, 18, 5, 9, "iron_bars");
    t.air(14, 3, 9, 15, 3, 9);
    Books.lectern(t, 17, 3, 11, "north", TAX);
    t.fill(9, 3, Z0 + 1, 9, 8, Z1 - 1, p.wood());
    t.air(9, 3, 11, 9, 4, 11);
    Doors.door(t, 9, 3, 11, p.door(), "east", "left");
    VaultFixtures.marker(t, 6, 3, 10, "barracks");
  }

  private static void bellTower(final Template t, final CustomsPalette p) {
    t.fill(13, 15, 9, 17, 15, 11, p.base());
    t.air(14, 16, 10, 14, 16, 10);
    for (final int[] post : new int[][] {{13, 9}, {17, 9}, {13, 11}, {17, 11}}) {
      t.fill(post[0], 16, post[1], post[0], 18, post[1], of(p.log(), "axis", "y"));
    }
    t.fill(13, 19, 9, 17, 19, 11, HallShell.ROOF_SLAB);
    t.fill(14, 19, 10, 16, 19, 10, "waxed_oxidized_cut_copper");
    t.set(15, 20, 10, "lightning_rod");
    VaultFixtures.bell(t, 15, 18, 10, "north", "ceiling");
    t.fill(15, 3, 11, 15, 14, 11, p.base());
    VaultFixtures.bellPull(t, new Pos(15, 18, 10), 15, 4, 12, "south", 17);
  }

  private static void exemptions(final Template t) {
    for (final int x : new int[] {12, 18}) {
      t.exempt(x, 11, 6, "ROOM", ROOF_VOID_REASON);
    }
    for (final int x : new int[] {2, 28}) {
      t.exempt(x, 17, 10, "OVERHANG", OVERHANG_REASON);
    }
  }

  private static void fixtures(final Template t) {
    VaultFixtures.marker(t, 15, 3, 12, "turnkey_post");
    VaultFixtures.marker(t, 24, 3, 5, "turnkey_post");
    VaultFixtures.marker(t, 12, 3, 6, "bellringer_post");
    VaultFixtures.marker(t, 15, 3, 6, "route");
    VaultFixtures.marker(t, 25, 3, 5, "route");
    VaultFixtures.marker(t, 11, 3, 13, "route");
    VaultFixtures.marker(t, 18, 3, 6, "route");
    VaultFixtures.lamp(t, 12, 8, 5);
    t.set(12, 9, 5, of("chain", "axis", "y"));
    VaultFixtures.lamp(t, 18, 8, 15);
    t.set(18, 9, 15, of("chain", "axis", "y"));
    VaultFixtures.marker(t, 15, 3, 15, "entrance");
    VaultFixtures.marker(t, 15, 3, 4, "sea_door_way");
    Furnishing.onlyAir(t, 13, 3, 12, 17, 3, 15, "cyan_carpet");
  }
}
