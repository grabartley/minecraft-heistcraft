package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class MintVent {

  static final int W = 7;
  static final int H = 24;
  static final int D = 7;

  private MintVent() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/mint/vent_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "stone_bricks");
    t.air(2, 0, 2, 4, H - 1, 4);
    t.fill(1, 0, 1, 5, H - 1, 1, "deepslate_bricks");
    t.fill(1, 0, 5, 5, H - 1, 5, "deepslate_bricks");
    t.fill(1, 0, 1, 1, H - 1, 5, "deepslate_bricks");
    t.fill(5, 0, 1, 5, H - 1, 5, "deepslate_bricks");
    for (int y = 0; y < H; y++) {
      t.set(3, y, 4, of("ladder", "facing", "north"));
    }
    final String lantern = variant.equals("b") ? "soul_lantern" : "lantern";
    for (int y = 4; y < H; y += 8) {
      for (final int x : new int[] {2, 4}) {
        t.set(x, y, 2, "deepslate_bricks");
        t.set(x, y + 1, 2, of(lantern, "hanging", "false"));
      }
    }
    t.jigsaw(
        3,
        H - 1,
        3,
        "up",
        "mint_vent_top",
        "mint_head",
        "minecraft:empty",
        "minecraft:air",
        "aligned",
        "north",
        0);
    t.jigsaw(
        3,
        0,
        3,
        "down",
        "mint_vent_bottom",
        "mint_foundry_top",
        NAMESPACE + "vault/mint/foundry",
        "minecraft:air",
        "aligned",
        "north",
        0);
    return t;
  }
}
