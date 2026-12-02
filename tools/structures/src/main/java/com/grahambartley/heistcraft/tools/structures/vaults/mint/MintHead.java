package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class MintHead {

  private MintHead() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/mint/head_" + variant, 11, 11, 11);
    final String base = variant.equals("a") ? "cobblestone" : "cobbled_deepslate";
    t.fill(1, 0, 1, 9, 1, 9, base);
    t.fill(3, 0, 3, 7, 5, 7, base);
    t.air(4, 1, 4, 6, 5, 6);
    t.fill(3, 6, 3, 7, 6, 7, "iron_bars");
    t.air(4, 6, 4, 6, 6, 6);
    t.fill(2, 7, 2, 8, 7, 8, of("polished_blackstone_slab", "type", "bottom"));
    t.fill(3, 7, 3, 7, 7, 7, "polished_blackstone_bricks");
    t.fill(4, 8, 4, 6, 9, 6, "polished_blackstone_bricks");
    t.set(5, 10, 5, of("polished_blackstone_brick_slab", "type", "bottom"));
    t.air(5, 8, 5, 5, 9, 5);
    t.air(5, 1, 3, 5, 2, 3);
    t.air(4, 1, 1, 6, 3, 2);
    t.set(5, 3, 3, base);
    Doors.door(t, 5, 1, 3, "spruce_door", "south");
    t.fill(5, 0, 5, 5, 0, 5, AIR);
    for (int y = 0; y < 6; y++) {
      t.set(5, y, 6, base);
      t.set(5, y, 5, of("ladder", "facing", "north"));
    }
    t.set(5, 5, 4, of("lantern", "hanging", "true"));
    t.jigsaw(
        5,
        0,
        4,
        "down",
        "mint_head",
        "mint_vent_top",
        NAMESPACE + "vault/mint/vent",
        "minecraft:" + base,
        "aligned",
        "north",
        0);
    return t;
  }
}
