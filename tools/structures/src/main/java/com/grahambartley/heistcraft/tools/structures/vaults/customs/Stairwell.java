package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Stairwell {

  static final int PLINTH = 14;
  static final int STAIR_ROWS = 44;
  static final int W = 10;
  static final int D = 10;

  record Built(Template template, Stairs.SpiralEnd end) {}

  private Stairwell() {}

  static Built build(final String variant) {
    return build(variant, STAIR_ROWS - PLINTH);
  }

  static Built build(final String variant, final int h) {
    final Template t = new Template("vault/customs_house/stairwell_" + variant, W, h, D);
    t.fill(0, 0, 0, W - 1, h - 1, D - 1, "stone_bricks");
    t.air(1, 1, 1, 8, h - 1, 8);
    t.fill(3, 0, 3, 5, h - 1, 5, variant.equals("a") ? "stone_bricks" : "prismarine_bricks");
    t.fill(1, 0, 1, 8, 0, 8, "smooth_stone");
    return new Built(
        t, Stairs.spiral(t, 1, 1, 2, 15, "stone_brick_stairs", "smooth_stone", STAIR_ROWS));
  }

  static Template finished(final String variant) {
    final Built built = build(variant);
    final Template t = built.template();
    final int h = t.sizeY();
    final int yy = built.end().y() + STAIR_ROWS;
    final int z = 1 + built.end().cornerZ();
    t.fill(1, yy, 1, 8, yy, 8, "smooth_stone");
    t.fill(3, yy, 3, 5, yy, 5, "stone_bricks");
    t.jigsaw(
        9,
        yy,
        z,
        "east",
        "customs_tunnel_out",
        "customs_tunnel_in",
        NAMESPACE + "vault/customs_house/tunnel",
        "minecraft:stone_bricks",
        "aligned",
        "north",
        0);
    t.air(9, yy + 1, z - 1, 9, yy + 3, z + 1);
    VaultFixtures.marker(t, 7, yy + 1, z + 1, "way_out");
    t.jigsaw(
        4,
        h - 1,
        4,
        "up",
        "customs_stair_top",
        "customs_stairs",
        "minecraft:empty",
        "minecraft:stone_bricks",
        "aligned",
        "north",
        0);
    return t;
  }
}
