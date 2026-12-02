package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class VaultStair {

  static final int SIDES = 9;
  static final int[][] LIGHTS = {{0, 2}, {8, 2}, {8, 7}, {0, 7}};
  static final int W = 9;
  static final int D = 9;
  static final int BOTTOM = 1;
  static final int TOP = 1 + SIDES * 3;
  static final int H = TOP + 6;

  private VaultStair() {}

  static Template build(final String variant) {
    final boolean light = variant.equals("a");
    final Template t = new Template("vault/waystation/vault_stair_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "stone_bricks");
    t.air(1, BOTTOM + 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, BOTTOM, 1, W - 2, BOTTOM, D - 2, light ? "polished_andesite" : "polished_deepslate");
    t.fill(3, 0, 3, 5, H - 1, 5, light ? "stone_bricks" : "deepslate_bricks");
    Stairs.spiral(t, 1, 1, TOP, SIDES, "stone_brick_stairs", "smooth_stone", 0);
    for (int side = 1; side < SIDES; side++) {
      final int[] lamp = LIGHTS[side % 4];
      t.set(lamp[0], TOP - side * 3 + 3, lamp[1], "sea_lantern");
    }
    t.air(0, TOP + 1, 1, 0, TOP + 3, 2);
    t.air(W - 1, BOTTOM + 1, 1, W - 1, BOTTOM + 3, 2);
    VaultFixtures.marker(t, 7, BOTTOM + 1, 2, "way_out");
    t.jigsaw(
        0,
        TOP,
        1,
        "west",
        "waystation_stair_top",
        "waystation_stair_door",
        Template.EMPTY_POOL,
        of("stone_bricks"),
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        BOTTOM,
        1,
        "east",
        "waystation_room_door",
        "waystation_room",
        NAMESPACE + "vault/waystation/vault_room",
        of("stone_bricks"),
        "aligned",
        "north",
        0);
    return t;
  }
}
