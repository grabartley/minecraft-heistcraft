package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class OreLine {

  private OreLine() {}

  static void build(final Template t, final String variant) {
    final boolean a = variant.equals("a");
    final int turn = a ? 34 : 18;
    t.fill(1, 2, 12, turn - 1, 2, 12, of("rail", "shape", "east_west"));
    t.set(turn, 2, 12, of("rail", "shape", "south_west"));
    t.fill(turn, 2, 13, turn, 2, 18, of("rail", "shape", "north_south"));
    Furnishing.oreCart(t, turn, 2, 16, "deepslate_iron_ore");
    Furnishing.oreCart(t, 10, 2, 12, a ? "coal_ore" : "deepslate_iron_ore");
    if (a) {
      bin(t, 30, 18, 33, 22, "deepslate_iron_ore");
      bin(t, 35, 18, 38, 22, "gravel");
      Furnishing.heap(t, 18, 2, 21, 2, "deepslate_iron_ore", "cobbled_deepslate");
    } else {
      bin(t, 32, 18, 36, 22, "gravel");
      bin(t, 16, 19, 20, 22, "deepslate_iron_ore");
    }
  }

  static void bin(
      final Template t, final int x0, final int z0, final int x1, final int z1, final String ore) {
    t.fill(x0, 2, z0, x1, 2, z1, of("stripped_spruce_log", "axis", "x"));
    t.fill(x0 + 1, 2, z0 + 1, x1 - 1, 2, z1 - 1, ore);
    t.fill(x0 + 1, 3, z0 + 1, x1 - 1, 3, z1 - 1, ore);
  }
}
