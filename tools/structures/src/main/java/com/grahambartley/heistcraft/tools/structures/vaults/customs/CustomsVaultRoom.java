package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CustomsVaultRoom {

  static final String SHELL = NAMESPACE + "reinforced_cut_copper";
  static final int W = 25;
  static final int H = 10;
  static final int D = 17;

  private CustomsVaultRoom() {}

  static Template build(final String variant) {
    final boolean a = variant.equals("a");
    final Template t = new Template("vault/customs_house/vault_room_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL);
    t.air(1, 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 1, D - 2, "waxed_cut_copper");
    t.fill(1, 1, 7, W - 2, 1, 9, "smooth_stone");
    VaultFixtures.seed(t, 0, 2, 8, "east", "copper", 2, 3);
    t.air(0, 3, 8, 0, 4, 9);
    t.air(0, 2, 9, 0, 2, 9);
    for (int x = 4; x < W - 2; x += 5) {
      for (final int z : new int[] {1, D - 2}) {
        t.fill(x, 2, z, x, H - 2, z, a ? "waxed_copper_block" : "waxed_exposed_copper");
      }
      t.fill(x, H - 2, 1, x, H - 2, D - 2, "waxed_cut_copper");
    }
    for (final int x : new int[] {9, 14, 19}) {
      t.set(x, H - 2, 8, "waxed_copper_grate");
      t.fill(x - 1, H - 2, 8, x - 1, H - 2, 8, "waxed_copper_grate");
      t.set(x + 1, H - 2, 8, "waxed_copper_grate");
      VaultFixtures.marker(t, x, H - 3, 8, "fluid_source");
    }
    final int[] rows = a ? new int[] {5, 10, 15} : new int[] {6, 11, 16};
    for (final int rx : rows) {
      for (final int z : new int[] {3, 4, 12, 13}) {
        t.fill(rx, 2, z, rx + 1, 3, z, "waxed_chiseled_copper");
      }
    }
    VaultFixtures.box(t, rows[0], 2, 5, "south");
    VaultFixtures.box(t, rows[0], 2, 11, "north");
    VaultFixtures.box(t, rows[1], 2, 5, "south");
    VaultFixtures.box(t, rows[1], 2, 11, "north");
    VaultFixtures.box(t, rows[2], 2, 5, "south", "bonus");
    t.fill(20, 2, 5, 20, 4, 7, "iron_bars");
    t.fill(20, 2, 9, 20, 4, 11, "iron_bars");
    t.fill(21, 1, 6, 23, 1, 10, "waxed_oxidized_cut_copper");
    VaultFixtures.box(t, 23, 2, 8, "west", "top");
    VaultFixtures.crewBox(t, 23, 2, 12, "west");
    for (final int[] lantern : new int[][] {{3, 3}, {3, 13}, {12, 8}, {22, 3}, {22, 13}}) {
      t.set(lantern[0], H - 2, lantern[1], of("soul_lantern", "hanging", "true"));
    }
    VaultFixtures.highLamp(t, 7, H - 2, 8);
    Furnishing.lockers(t, 2, 2, 1, W - 3, 5, 1, "south");
    Furnishing.lockers(t, 2, 2, D - 2, W - 3, 5, D - 2, "north");
    for (final int rx : rows) {
      t.fill(rx, 4, 3, rx, 4, 4, "waxed_cut_copper_slab");
      t.fill(rx + 1, 4, 12, rx + 1, 4, 13, "waxed_cut_copper_slab");
    }
    t.jigsaw(
        0,
        1,
        8,
        "west",
        "customs_room",
        "customs_tunnel_end",
        "minecraft:empty",
        SHELL,
        "aligned",
        "north",
        0);
    return t;
  }
}
