package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Roofs;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;

final class ReserveHead {

  static final Map<String, Object> NOTE =
      Books.writtenBook("Keeper Notes", Books.LORE_AUTHOR, Books.ledgerPages("reserve", 1, 2));
  static final String OVERHANG_REASON = "the ridge end of the roof overhangs like an eave";

  private ReserveHead() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/deep_reserve/head_" + variant, 15, 20, 15);
    shell(t, variant);
    tower(t);
    furnish(t);
    for (final int x : new int[] {1, 13}) {
      t.exempt(x, 11, 7, "OVERHANG", OVERHANG_REASON);
    }
    t.jigsaw(
        7,
        0,
        7,
        "down",
        "reserve_head",
        "reserve_shaft_top",
        NAMESPACE + "vault/deep_reserve/shaft_upper",
        "minecraft:air",
        "aligned",
        "north",
        0);
    return t;
  }

  private static void shell(final Template t, final String variant) {
    t.fill(2, 0, 2, 12, 0, 12, "cobbled_deepslate");
    t.fill(2, 1, 2, 12, 5, 12, "deepslate_bricks");
    t.air(3, 1, 3, 11, 5, 11);
    Roofs.gableX(
        t, 2, 12, 2, 12, 6, "dark_oak_stairs", "dark_oak_slab", of("dark_oak_planks"), null, 1);
    if (variant.equals("b")) {
      for (int x = 3; x < 8; x++) {
        t.air(x, 6, 3, x, 10, 6);
        t.air(x, 6, 2, x, 7, 2);
      }
    }
    t.air(7, 1, 12, 7, 3, 12);
    t.air(6, 1, 12, 6, 3, 12);
    t.air(2, 3, 7, 2, 4, 7);
    t.set(12, 3, 7, of("glass_pane"));
  }

  private static void tower(final Template t) {
    t.fill(4, 0, 4, 10, 1, 10, "polished_deepslate");
    t.air(5, 0, 5, 9, 1, 9);
    t.fill(5, 2, 5, 5, 1, 5, "dark_oak_fence");
    for (final int[] post : new int[][] {{4, 4}, {10, 4}, {4, 10}, {10, 10}}) {
      t.fill(post[0], 2, post[1], post[0], 12, post[1], of("dark_oak_log", "axis", "y"));
    }
    t.fill(4, 13, 4, 10, 13, 4, of("dark_oak_log", "axis", "x"));
    t.fill(4, 13, 10, 10, 13, 10, of("dark_oak_log", "axis", "x"));
    t.fill(7, 13, 4, 7, 13, 10, of("dark_oak_log", "axis", "z"));
    t.fill(7, 3, 7, 7, 12, 7, of("chain", "axis", "y"));
    for (int y = 0; y < 2; y++) {
      t.set(7, y, 9, of("ladder", "facing", "north"));
    }
    t.set(7, 1, 11, of("polished_deepslate_stairs", "facing", "north", "half", "bottom"));
    t.fill(5, 2, 4, 9, 2, 4, "dark_oak_fence");
    t.fill(4, 2, 5, 4, 2, 9, "dark_oak_fence");
    t.fill(10, 2, 5, 10, 2, 9, "dark_oak_fence");
    t.fill(5, 2, 10, 6, 2, 10, "dark_oak_fence");
    t.fill(8, 2, 10, 9, 2, 10, "dark_oak_fence");
  }

  private static void furnish(final Template t) {
    t.fill(3, 1, 3, 3, 2, 4, "barrel");
    t.set(11, 1, 11, "barrel");
    Books.lectern(t, 11, 1, 8, "west", NOTE);
    Books.notice(t, 3, 3, 10, "east", "dark_oak", "reserve", "evacuate", 4);
    t.set(8, 1, 11, of("lantern", "hanging", "false"));
    t.set(9, 1, 3, "barrel");
    t.set(7, 0, 10, "polished_deepslate");
  }
}
