package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.SkinWall.BASE;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.SkinWall.TOP;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class SkinEnd {

  static final int L = 49;
  static final int H = 24 + TreasuryLayout.SKIN_DROP + 16;
  static final int D = 12;

  private SkinEnd() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/skin_end_" + variant, L, H, D);
    SkinWall.face(t, L);
    for (int x = 9; x < L - 8; x += 8) {
      Buttresses.buttress(t, x, 1, 0, 1, 1, 0, BASE + 1, TOP - 2);
    }
    for (int x = 13; x < L - 10; x += 8) {
      SkinWall.baySlits(t, x);
    }
    for (final int cx : new int[] {5, L - 6}) {
      Towers.tower(t, cx, 5, variant.equals("a") ? 5 : 4, BASE - 2, TOP + 8);
    }
    t.jigsaw(
        24,
        BASE + 12,
        0,
        "north",
        "treasury_skin_end",
        "treasury_room_side",
        "minecraft:empty",
        "minecraft:polished_blackstone_bricks",
        "aligned",
        "north",
        0);
    return t;
  }
}
