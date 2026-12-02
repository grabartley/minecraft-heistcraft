package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class VaultKeel {

  static final int W = 35;
  static final int H = 16;
  static final int D = 35;

  private VaultKeel() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/vault_keel_" + variant, W, H, D);
    Keels.hullKeel(t, 0, W - 1, 0, D - 1, H - 1, 12);
    t.jigsaw(
        17,
        H - 1,
        17,
        "up",
        "treasury_keel",
        "treasury_room_bottom",
        "minecraft:empty",
        "minecraft:blackstone",
        "aligned",
        "north",
        0);
    return t;
  }
}
