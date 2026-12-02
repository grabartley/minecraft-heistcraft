package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CustomsTunnel {

  static final int W = 16;

  private CustomsTunnel() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/customs_house/tunnel_" + variant, W, 6, 5);
    t.fill(0, 0, 0, W - 1, 5, 4, "stone_bricks");
    t.air(0, 1, 1, W - 1, 3, 3);
    t.fill(0, 1, 1, W - 1, 1, 3, "smooth_stone");
    t.air(0, 2, 1, W - 1, 3, 3);
    for (int x = 1; x < W; x += 4) {
      if (variant.equals("b")) {
        t.fill(x, 2, 1, x, 3, 1, "waxed_copper_grate");
      }
      if (x % 8 == 5) {
        t.set(x, 4, 2, of("lantern", "hanging", "true"));
      }
      t.fill(x, 4, 1, x, 4, 3, "waxed_cut_copper");
    }
    t.fill(0, 4, 2, W - 1, 4, 2, "waxed_cut_copper");
    VaultFixtures.lamp(t, 9, 4, 2);
    t.set(5, 3, 2, of("lantern", "hanging", "true"));
    VaultFixtures.marker(t, 11, 2, 2, "way_out");
    t.jigsaw(
        0,
        1,
        2,
        "west",
        "customs_tunnel_in",
        "customs_tunnel_out",
        "minecraft:empty",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        1,
        2,
        "east",
        "customs_tunnel_end",
        "customs_room",
        NAMESPACE + "vault/customs_house/vault_room",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
    return t;
  }
}
