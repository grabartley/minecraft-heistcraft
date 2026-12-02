package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.SkinWall.BASE;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.SkinWall.TOP;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class SkinSide {

  static final int L = 35;
  static final int H = 24 + TreasuryLayout.SKIN_DROP + 4;
  static final int D = 8;

  private SkinSide() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/skin_side_" + variant, L, H, D);
    SkinWall.face(t, L);
    for (int x = 4; x < L - 1; x += 9) {
      Buttresses.buttress(t, x, 1, 0, 1, 1, 0, BASE + 1, TOP - 2);
    }
    for (int x = 8; x < L - 3; x += 9) {
      SkinWall.baySlits(t, x);
    }
    if (variant.equals("b")) {
      Towers.tower(t, 17, 5, 3, BASE + 8, TOP + 6);
    }
    for (final int y : new int[] {1, 3}) {
      t.exempt(34, y, 0, "OVERHANG", "the end course of the wall face steps out like a corbel");
    }
    t.jigsaw(
        17,
        BASE + 12,
        0,
        "north",
        "treasury_skin",
        "treasury_room_side",
        "minecraft:empty",
        "minecraft:polished_blackstone_bricks",
        "aligned",
        "north",
        0);
    return t;
  }
}
