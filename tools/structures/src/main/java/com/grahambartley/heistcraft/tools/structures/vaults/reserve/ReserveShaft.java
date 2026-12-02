package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class ReserveShaft {

  static final int SEG = 32;
  private static final int W = 9;
  private static final int D = 9;

  private ReserveShaft() {}

  static Template build(final String name, final String pool, final String variant) {
    final int h = SEG;
    final Template t = new Template("vault/deep_reserve/shaft_" + name + "_" + variant, W, h, D);
    t.fill(
        0, 0, 0, W - 1, h - 1, D - 1, name.equals("upper") ? "stone_bricks" : "deepslate_bricks");
    t.air(2, 0, 2, 6, h - 1, 6);
    t.air(3, 0, 3, 5, h - 1, 5);
    for (int y = 0; y < h; y++) {
      t.set(4, y, 6, of("ladder", "facing", "north"));
    }
    t.fill(4, 0, 7, 4, h - 1, 7, "polished_deepslate");
    for (int y = 4; y < h; y += 9) {
      t.fill(2, y, 2, 6, y, 2, of("dark_oak_log", "axis", "x"));
      t.fill(2, y, 3, 2, y, 5, of("dark_oak_log", "axis", "z"));
      t.fill(6, y, 3, 6, y, 5, of("dark_oak_log", "axis", "z"));
      t.fill(2, y, 6, 3, y, 6, of("dark_oak_log", "axis", "x"));
      t.fill(5, y, 6, 6, y, 6, of("dark_oak_log", "axis", "x"));
      t.set(2, y - 1, 2, of("soul_lantern", "hanging", "true"));
    }
    if (name.equals("lower")) {
      if (variant.equals("b")) {
        t.fill(2, 7, 3, 3, 12, 4, "sculk");
      }
      for (int y = 0; y < h; y += 5) {
        t.set(6, y, 3, of("sculk_vein", "west", "true", "down", "false"));
      }
    }
    t.fill(2, 0, 2, 6, 0, 6, AIR);
    t.set(4, 0, 6, of("ladder", "facing", "north"));
    t.jigsaw(
        4,
        h - 1,
        4,
        "up",
        "reserve_shaft_top",
        "reserve_shaft_join",
        "minecraft:empty",
        "minecraft:air",
        "aligned",
        "north",
        0);
    t.jigsaw(
        4,
        0,
        4,
        "down",
        "reserve_shaft_join",
        "reserve_shaft_top",
        NAMESPACE + pool,
        "minecraft:air",
        "aligned",
        "north",
        0);
    return t;
  }
}
