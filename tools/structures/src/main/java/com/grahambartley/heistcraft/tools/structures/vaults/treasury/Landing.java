package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Landing {

  static final int W = 12;
  static final int H = 16;
  static final int D = 11;
  static final int DECK = 10;

  private Landing() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/landing_" + variant, W, H, D);
    t.fill(0, DECK, 3, 2, DECK, 7, "smooth_basalt");
    t.air(0, DECK + 1, 3, 1, DECK + 4, 7);
    for (int k = 0; k < 5; k++) {
      t.fill(
          2 + k,
          DECK - k,
          3,
          2 + k,
          DECK - k,
          7,
          of("blackstone_stairs", "facing", "west", "half", "bottom"));
      t.air(2 + k, DECK - k + 1, 3, 2 + k, DECK + 3, 7);
    }
    t.fill(7, 5, 2, W - 1, 5, 8, "blackstone");
    t.air(7, 6, 3, W - 1, 10, 7);
    Ramparts.rail(t, 8, 6, 2);
    t.fill(9, 6, 8, 9, 8, 8, of("polished_basalt", "axis", "y"));
    t.jigsaw(
        0,
        DECK,
        5,
        "west",
        "treasury_landing",
        "treasury_bridge_far",
        "minecraft:empty",
        "minecraft:smooth_basalt",
        "aligned",
        "north",
        0);
    return t;
  }
}
