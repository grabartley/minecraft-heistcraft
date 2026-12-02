package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Road {

  static final String POOL = NAMESPACE + "vault/waystation/road";
  static final String CONNECTOR = "waystation_road";
  static final String PATH = "minecraft:dirt_path";

  private Road() {}

  static Template straight(final String variant) {
    final Template t = new Template("vault/waystation/road_" + variant, 16, 3, 2);
    for (int x = 0; x < 16; x++) {
      for (int z = 0; z < 2; z++) {
        t.set(x, 0, z, "dirt_path");
      }
    }
    if (variant.equals("b")) {
      for (final int x : new int[] {3, 4, 9, 10}) {
        t.set(x, 0, 0, "coarse_dirt");
        t.set(x + 1, 0, 1, "gravel");
      }
    }
    t.jigsaw(0, 0, 0, "west", CONNECTOR, CONNECTOR, POOL, PATH, "aligned", "north", 0);
    t.jigsaw(15, 0, 0, "east", CONNECTOR, CONNECTOR, POOL, PATH, "aligned", "north", 0);
    return t;
  }

  static Template end() {
    final Template t = new Template("vault/waystation/road_end", 8, 3, 2);
    for (int x = 0; x < 8; x++) {
      for (int z = 0; z < 2; z++) {
        if (x < 5 || (x + z) % 2 == 0) {
          t.set(x, 0, z, x < 4 ? "dirt_path" : "coarse_dirt");
        }
      }
    }
    t.jigsaw(
        0, 0, 0, "west", CONNECTOR, CONNECTOR, Template.EMPTY_POOL, PATH, "aligned", "north", 0);
    return t;
  }
}
