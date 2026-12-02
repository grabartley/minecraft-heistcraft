package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Cistern {

  static final int W = 25;
  static final int H = 8;
  static final int D = 21;

  private Cistern() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/bank/cistern_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "prismarine_bricks");
    t.fill(1, 1, 1, W - 2, 5, D - 2, "water");
    t.air(1, 6, 1, W - 2, 6, D - 2);
    for (final int x : new int[] {5, 11, 17}) {
      for (final int z : new int[] {5, 13}) {
        t.fill(x, 1, z, x, 6, z, variant.equals("b") ? "dark_prismarine" : "prismarine_bricks");
      }
    }
    t.jigsaw(
        12,
        H - 1,
        10,
        "up",
        "bank_cistern_top",
        "bank_room_floor",
        "minecraft:empty",
        "minecraft:prismarine_bricks",
        "aligned",
        "north",
        0);
    return t;
  }
}
