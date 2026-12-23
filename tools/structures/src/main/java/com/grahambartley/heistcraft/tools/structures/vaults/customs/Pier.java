package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Pier {

  static final int PILINGS = 16;
  static final int W = 11;
  static final int H = 22 + PILINGS;
  static final int D = 26;
  static final int DECK = 12 + PILINGS;

  private static final int LANDING = 5;

  private Pier() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/customs_house/pier_" + variant, W, H, D);
    deck(t);
    boatLadder(t);
    if (variant.equals("a")) {
      t.fill(2, DECK + 1, 2, 3, DECK + 1, 4, "barrel");
      t.set(2, DECK + 2, 3, "barrel");
      t.fill(7, DECK + 1, 3, 7, DECK + 5, 3, of("spruce_log", "axis", "y"));
      t.fill(7, DECK + 5, 3, 7, DECK + 5, 9, of("spruce_log", "axis", "z"));
      t.fill(7, DECK + 3, 9, 7, DECK + 4, 9, of("chain", "axis", "y"));
    } else {
      t.fill(6, DECK + 1, 9, 7, DECK + 1, 11, "barrel");
    }
    tollHouse(t);
    for (final int z : new int[] {7, 13, 18}) {
      VaultFixtures.marker(t, 5, DECK - 1, z, "drowned_post");
    }
    VaultFixtures.marker(t, 5, DECK + 1, 21, "route");
    VaultFixtures.marker(t, 5, DECK + 1, 10, "route");
    VaultFixtures.marker(t, 4, DECK + 1, 6, "turnkey_post");
    t.jigsaw(
        5,
        DECK,
        D - 1,
        "south",
        "customs_pier",
        "customs_pier",
        "minecraft:empty",
        "minecraft:spruce_planks",
        "aligned",
        "north",
        0);
    return t;
  }

  private static void deck(final Template t) {
    t.fill(1, DECK, 0, 9, DECK, D - 1, "spruce_planks");
    for (int z = 0; z < D; z += 5) {
      for (final int x : new int[] {1, 9}) {
        t.fill(x, 0, z, x, DECK + 2, z, of("spruce_log", "axis", "y"));
      }
      t.fill(1, DECK - 1, z, 9, DECK - 1, z, of("spruce_log", "axis", "x"));
    }
    t.fill(1, DECK + 1, 0, 1, DECK + 1, D - 1, "spruce_fence");
    t.fill(9, DECK + 1, 0, 9, DECK + 1, D - 1, "spruce_fence");
    t.air(2, DECK + 1, 0, 8, DECK + 4, D - 2);
    for (int z = 0; z < D; z += 5) {
      t.set(1, DECK + 2, z, of("spruce_log", "axis", "y"));
      t.set(9, DECK + 2, z, of("spruce_log", "axis", "y"));
      t.set(1, DECK + 3, z, of("lantern", "hanging", "false"));
      t.set(9, DECK + 3, z, of("lantern", "hanging", "false"));
    }
    t.air(4, DECK + 1, 0, 6, DECK + 1, 0);
    t.set(1, DECK + 1, 0, "spruce_fence");
    t.set(9, DECK + 1, 0, "spruce_fence");
  }

  private static void boatLadder(final Template t) {
    t.fill(LANDING, 0, 1, LANDING, DECK - 1, 1, of("spruce_log", "axis", "y"));
    t.fill(LANDING, 0, 0, LANDING, DECK, 0, of("ladder", "facing", "north"));
  }

  private static void tollHouse(final Template t) {
    for (int x = 2; x < 9; x++) {
      for (int z = 19; z < 25; z++) {
        if (x == 2 || x == 8 || z == 19 || z == 24) {
          for (int y = DECK + 1; y < DECK + 7; y++) {
            t.set(
                x,
                y,
                z,
                (y + x + z) % 5 != 0 ? "waxed_oxidized_cut_copper" : "waxed_oxidized_copper");
          }
        }
      }
    }
    t.air(4, DECK + 1, 24, 6, DECK + 3, 24);
    t.fill(3, DECK + 1, 20, 7, DECK + 1, 23, AIR);
    t.air(4, DECK + 1, 19, 6, DECK + 3, 19);
    t.fill(1, DECK + 7, 18, 9, DECK + 7, 25, "waxed_oxidized_cut_copper_slab");
    t.fill(3, DECK + 8, 20, 7, DECK + 8, 23, "waxed_oxidized_cut_copper_slab");
    t.set(5, DECK + 9, 21, "lightning_rod");
    t.fill(4, DECK + 4, 19, 6, DECK + 5, 19, "glass");
    t.fill(4, DECK + 4, 24, 6, DECK + 5, 24, "glass");
    t.set(5, DECK + 6, 21, of("lantern", "hanging", "true"));
  }
}
