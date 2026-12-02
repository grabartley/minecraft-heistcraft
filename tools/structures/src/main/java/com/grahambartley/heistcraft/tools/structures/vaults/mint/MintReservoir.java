package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class MintReservoir {

  static final int W = 27;
  static final int H = 6;
  static final int D = 21;

  private MintReservoir() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/mint/reservoir_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "polished_blackstone_bricks");
    t.fill(1, 1, 1, W - 2, 3, D - 2, "lava");
    t.air(1, 4, 1, W - 2, 4, D - 2);
    for (int x = 4; x < W - 1; x += 6) {
      t.fill(x, 1, 1, x, 4, D - 2, "polished_blackstone_bricks");
      t.air(x, 1, 7, x, 3, 11);
      t.fill(x, 1, 7, x, 3, 11, "lava");
    }
    t.jigsaw(
        13,
        0,
        10,
        "down",
        "mint_reservoir_floor",
        "mint_room_top",
        "minecraft:empty",
        "minecraft:polished_blackstone_bricks",
        "aligned",
        "north",
        0);
    return t;
  }
}
