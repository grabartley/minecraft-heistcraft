package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CoalCellar {

  static final int W = 8;
  static final int H = 11;
  static final int D = 7;

  private CoalCellar() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/bank/coal_cellar_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "stone_bricks");
    t.air(0, 3, 1, W - 1, 7, 5);
    t.fill(0, 2, 1, W - 1, 2, 5, "cobblestone");
    t.fill(0, 3, 1, 0, 7, 5, "stone_bricks");
    t.air(0, 3, 3, 0, 5, 3);
    t.fill(W - 1, 3, 1, W - 1, 7, 5, "stone_bricks");
    t.air(W - 1, 3, 2, W - 1, 6, 4);
    t.fill(2, 3, 5, 5, 3, 5, of("smooth_stone_slab", "type", "bottom"));
    t.fill(3, 3, 1, 5, 4, 1, "barrel");
    if (variant.equals("b")) {
      t.fill(2, 3, 1, 2, 3, 1, "coal_block");
    }
    t.set(4, 7, 3, of("lantern", "hanging", "true"));
    VaultFixtures.marker(t, 6, 3, 3, "coal_cellar_way");
    t.jigsaw(
        0,
        2,
        3,
        "west",
        "bank_coal",
        "bank_coal_door",
        "minecraft:empty",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        2,
        3,
        "east",
        "bank_coal_ramp",
        "bank_ramp",
        NAMESPACE + "vault/bank/coal_ramp",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
    return t;
  }
}
