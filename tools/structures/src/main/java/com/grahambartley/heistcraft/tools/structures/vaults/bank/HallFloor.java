package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.OX;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.OZ;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.SX;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.SZ;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;

final class HallFloor {

  static final Map<String, Object> LEDGER =
      Books.writtenBook("Bank Rules", Books.LORE_AUTHOR, Books.ledgerPages("bank", 1, 2));

  private HallFloor() {}

  static void bellsAndLights(final Template t) {
    for (final int x : new int[] {9, 25}) {
      t.fill(x, 11, 18, x, 13, 18, of("chain", "axis", "y"));
      VaultFixtures.bell(t, x, 10, 18, "east", "ceiling");
      VaultFixtures.bellPull(t, new Pos(x, 10, 18), x, 4, 15, "south");
    }
    for (final int[] lantern : new int[][] {{10, 21}, {24, 21}, {17, 18}}) {
      t.fill(lantern[0], 12, lantern[1], lantern[0], 13, lantern[1], of("chain", "axis", "y"));
      t.set(lantern[0], 11, lantern[1], of("lantern", "hanging", "true"));
    }
    VaultFixtures.lamp(t, 18, 12, 11);
    VaultFixtures.highLamp(t, 7, 13, 18);
    VaultFixtures.lamp(t, 26, 13, 18);
  }

  static void shafts(final Template t) {
    BankShafts.shaftWell(t, SX, SZ, 0, 13);
    t.fill(SX, 0, SZ, SX + 4, 1, SZ, "smooth_stone");
    t.air(SX + 4, 3, SZ + 1, SX + 4, 5, SZ + 2);
    BankShafts.cageRow(t, SX + 4, 3, SZ + 1, SZ + 2);
    t.fill(SX + 3, 2, SZ + 1, SX + 3, 2, SZ + 2, "smooth_stone_slab");
    t.air(OX + 2, 0, OZ, OX + 6, 2, OZ + 1);
    t.air(OX, 0, OZ, OX + 1, 2, OZ + 1);
    t.air(OX + 5, 0, OZ + 2, OX + 6, 2, OZ + 4);
    Stairs.spiral(t, OX, OZ, 2, 1, "stone_brick_stairs", "polished_andesite");
    t.fill(OX + 2, 3, OZ + 2, OX + 4, 3, OZ + 2, "iron_bars");
    t.fill(OX + 4, 3, OZ + 2, OX + 4, 3, OZ + 5, "iron_bars");
    t.fill(OX + 4, 3, OZ + 5, OX + 6, 3, OZ + 5, "iron_bars");
  }

  static void markers(final Template t) {
    VaultFixtures.marker(t, OX - 3, 3, OZ + 1, "way_out");
    VaultFixtures.marker(t, 27, 3, 11, "barracks");
    VaultFixtures.marker(t, 13, 3, 12, "turnkey_post");
    VaultFixtures.marker(t, 19, 3, 18, "turnkey_post");
    VaultFixtures.marker(t, 10, 3, 17, "turnkey_post");
    VaultFixtures.marker(t, 17, 3, 11, "bellringer_post");
    VaultFixtures.marker(t, 17, 3, 9, "bailiff_post");
    VaultFixtures.marker(t, 17, 3, 21, "route");
    VaultFixtures.marker(t, 7, 3, 18, "route");
    VaultFixtures.marker(t, 26, 3, 16, "route");
    VaultFixtures.marker(t, 17, 3, 7, "route");
    VaultFixtures.marker(t, 24, 3, 12, "route");
    VaultFixtures.marker(t, 17, 3, 22, "entrance");
    VaultFixtures.marker(t, 28, 3, 20, "roof_hatch_way");
  }

  static void lobby(final Template t, final BankPalette p) {
    Books.lectern(t, 19, 3, 11, "south", LEDGER);
    Furnishing.onlyAir(t, 16, 3, 15, 18, 3, 22, "red_carpet");
    t.fill(6, 3, 20, 6, 3, 21, of("dark_oak_stairs", "facing", "east", "half", "bottom"));
    for (final int[] pot : new int[][] {{6, 19}, {25, 21}}) {
      t.set(pot[0], 3, pot[1], "flower_pot");
    }
    for (final int x : TellerLine.COLUMNS) {
      for (final int z : new int[] {15, 17, 19}) {
        t.set(x, 3, z, "dark_oak_fence");
        t.set(x, 3, z + 1, p.pillar());
      }
    }
  }

  static void roofHatch(final Template t, final BankPalette p) {
    t.fill(27, 3, 19, 27, 8, 22, p.wall());
    t.fill(28, 3, 18, 29, 8, 18, p.wall());
    t.air(27, 3, 20, 27, 5, 21);
    for (final int z : new int[] {20, 21}) {
      for (final int y : new int[] {3, 4, 5}) {
        VaultFixtures.shutter(t, 27, y, z, "east");
      }
    }
    for (int y = 3; y < 16; y++) {
      t.set(29, y, 21, of("ladder", "facing", "west"));
    }
    t.set(29, 16, 21, of("iron_trapdoor", "facing", "east", "half", "bottom", "open", "false"));
    t.fill(28, 9, 19, 29, 9, 22, p.wall());
    t.set(29, 9, 21, of("ladder", "facing", "west"));
  }
}
