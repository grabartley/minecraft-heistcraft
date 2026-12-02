package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class VaultRoof {

  static final int W = 35;
  static final int H = TreasuryLayout.CEILING - (TreasuryLayout.START_Y + 5 + 24);
  static final int D = 35;
  static final int[][] TIERS = {{9, 25}, {11, 23}, {13, 21}};

  private VaultRoof() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/vault_roof_" + variant, W, H, D);
    for (int x = 0; x < W; x++) {
      for (int z = 0; z < D; z++) {
        t.set(x, 0, z, TreasuryStone.at(x, 0, z));
      }
    }
    Ramparts.battlements(t, 0, W - 1, 0, D - 1, 1);
    for (int i = 0; i < TIERS.length; i++) {
      tier(t, i, TIERS[i][0], TIERS[i][1]);
    }
    Towers.tower(t, 17, 17, 3, 13, 18);
    for (final int[] c : new int[][] {{5, 5}, {29, 5}, {5, 29}, {29, 29}}) {
      ChainRig.heavyChain(t, c[0], c[1], 1, H - 7);
      ChainRig.anchor(t, c[0], c[1], H - 6);
    }
    ChainRig.beam(t, 5, 29, 5, H - 5);
    ChainRig.beam(t, 5, 29, 29, H - 5);
    t.jigsaw(
        17,
        0,
        17,
        "down",
        "treasury_roof",
        "treasury_room_top",
        "minecraft:empty",
        "minecraft:polished_blackstone_bricks",
        "aligned",
        "north",
        0);
    return t;
  }

  private static void tier(final Template t, final int i, final int a, final int b) {
    for (int y = 1 + i * 4; y < 5 + i * 4; y++) {
      for (int x = a; x <= b; x++) {
        for (int z = a; z <= b; z++) {
          t.set(x, y, z, TreasuryStone.at(x, y, z));
        }
      }
    }
    Ramparts.battlements(t, a, b, a, b, 5 + i * 4);
    for (int x = a + 2; x < b - 1; x += 4) {
      t.fill(x, 2 + i * 4, a, x, 3 + i * 4, a, "iron_bars");
      t.fill(x, 2 + i * 4, b, x, 3 + i * 4, b, "iron_bars");
      t.set(x, 4 + i * 4, a, "shroomlight");
      t.set(x, 4 + i * 4, b, "shroomlight");
    }
  }
}
