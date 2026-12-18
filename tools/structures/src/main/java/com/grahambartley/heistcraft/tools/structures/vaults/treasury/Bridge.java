package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;

final class Bridge {

  static final int W = 48;
  static final int H = 18;
  static final int D = 9;
  static final int DECK = 10;
  static final List<String> ASH =
      List.of("smooth_basalt", "basalt", "blackstone", "smooth_basalt", "polished_basalt");

  private Bridge() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/bridge_" + variant, W, H, D);
    for (int x = 0; x < W; x++) {
      for (int z = 2; z < 7; z++) {
        t.set(x, DECK, z, ash(x, z));
      }
      Ramparts.rail(t, x, DECK + 1, 2);
      Ramparts.rail(t, x, DECK + 1, 6);
      t.air(x, DECK + 1, 3, x, DECK + 4, 5);
    }
    for (int x = 0; x < W; x += 12) {
      pier(t, x);
    }
    if (variant.equals("b")) {
      for (final int x : new int[] {17, 18, 33}) {
        t.set(x, DECK, 3, AIR);
        t.set(x, DECK, 6, AIR);
        t.set(x, DECK + 1, 6, AIR);
      }
    }
    t.jigsaw(
        0,
        DECK,
        4,
        "west",
        "treasury_bridge",
        "treasury_gate",
        "minecraft:empty",
        "minecraft:smooth_basalt",
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        DECK,
        4,
        "east",
        "treasury_bridge_far",
        "treasury_landing",
        TreasuryLayout.POOL + "landing",
        "minecraft:smooth_basalt",
        "aligned",
        "north",
        0);
    t.carve(0, H - 1);
    return t;
  }

  static String ash(final int x, final int z) {
    final String b = ASH.get(Math.floorMod(x * 3 + z * 5, 5));
    return b.equals("basalt") || b.equals("polished_basalt") ? of(b, "axis", "y") : b;
  }

  private static void pier(final Template t, final int x) {
    for (final int dz : new int[] {2, 6}) {
      t.fill(x, DECK - 10, dz, x + 1, DECK + 3, dz, TreasuryLayout.BRICKS);
      t.set(x, DECK + 4, dz, of("soul_lantern", "hanging", "false"));
    }
    for (int dx = 2; dx < 12; dx++) {
      final int rise = 5 - Math.min(dx - 2, 11 - dx);
      if (x + dx < W) {
        t.fill(x + dx, DECK - Math.max(rise, 1), 3, x + dx, DECK - 1, 5, "blackstone");
      }
    }
  }
}
