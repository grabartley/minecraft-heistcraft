package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class MintAdit {

  private MintAdit() {}

  static Template adit(final String variant, final int far) {
    final int w = 24;
    final Template t =
        new Template("vault/mint/adit" + "_far".repeat(far) + "_" + variant, w, 6, 7);
    t.air(0, 2, 1, w - 1, 5, 5);
    t.fill(0, 1, 1, w - 1, 1, 5, "gravel");
    t.fill(0, 0, 2, w - 1, 0, 4, "cobblestone");
    t.fill(0, 2, 3, w - 1, 2, 3, of("rail", "shape", "east_west"));
    for (int x = 2; x < w; x += 6) {
      t.fill(x, 2, 1, x, 4, 1, of("stripped_spruce_log", "axis", "y"));
      t.fill(x, 2, 5, x, 4, 5, of("stripped_spruce_log", "axis", "y"));
      t.fill(x, 5, 1, x, 5, 5, of("stripped_spruce_log", "axis", "z"));
      if (variant.equals("a") || x % 12 == 2) {
        t.set(x, 4, 3, of("lantern", "hanging", "true"));
      }
    }
    if (variant.equals("b")) {
      t.fill(14, 2, 1, 15, 2, 2, "cobblestone");
      t.set(14, 3, 1, "gravel");
    }
    t.jigsaw(
        w - 1,
        1,
        3,
        "east",
        "mint_adit_out",
        "mint_adit_in",
        "minecraft:empty",
        "minecraft:gravel",
        "aligned",
        "north",
        0);
    if (far == 2) {
      t.jigsaw(
          0,
          1,
          3,
          "west",
          "mint_adit_next",
          "mint_adit_out",
          NAMESPACE + "vault/mint/adit_end",
          "minecraft:gravel",
          "aligned",
          "north",
          0);
    } else {
      final String next = far > 0 ? "vault/mint/adit_far_far" : "vault/mint/adit_far";
      t.jigsaw(
          0,
          1,
          3,
          "west",
          "mint_adit_in",
          "mint_adit_out",
          NAMESPACE + next,
          "minecraft:gravel",
          "aligned",
          "north",
          0);
    }
    return t;
  }

  static Template mouth(final String variant) {
    final int w = 10;
    final Template t = new Template("vault/mint/mouth_" + variant, w, 8, 7);
    t.air(0, 2, 1, w - 1, 5, 5);
    t.fill(0, 1, 1, w - 1, 1, 5, "gravel");
    for (final int x : new int[] {w - 3, 3}) {
      t.fill(x, 2, 1, x, 5, 1, of("stripped_spruce_log", "axis", "y"));
      t.fill(x, 2, 5, x, 5, 5, of("stripped_spruce_log", "axis", "y"));
      t.fill(x, 6, 1, x, 6, 5, of("stripped_spruce_log", "axis", "z"));
    }
    t.fill(3, 7, 2, 3, 7, 4, of("spruce_slab", "type", "bottom"));
    t.set(3, 5, 3, of("lantern", "hanging", "true"));
    for (final int z : new int[] {0, 6}) {
      t.fill(1, 2, z, 1, 6, z, of("stripped_spruce_log", "axis", "y"));
    }
    t.fill(1, 7, 0, 1, 7, 6, of("stripped_spruce_log", "axis", "z"));
    t.set(1, 6, 3, of("chain", "axis", "y"));
    t.set(1, 5, 3, of("lantern", "hanging", "true"));
    t.fill(0, 2, 0, 0, 2, 1, "cobblestone");
    t.set(0, 3, 0, "gravel");
    t.jigsaw(
        w - 1,
        1,
        3,
        "east",
        "mint_adit_out",
        "mint_adit_next",
        "minecraft:empty",
        "minecraft:gravel",
        "aligned",
        "north",
        0);
    return t;
  }
}
