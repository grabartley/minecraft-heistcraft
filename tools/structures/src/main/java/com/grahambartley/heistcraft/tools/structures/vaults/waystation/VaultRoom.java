package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class VaultRoom {

  static final String SHELL_STONE = NAMESPACE + "reinforced_stone_bricks";
  static final String SHELL_DEEP = NAMESPACE + "reinforced_deepslate_bricks";
  static final int W = 15;
  static final int H = 7;
  static final int D = 12;

  private VaultRoom() {}

  static Template build(final String path, final String variant) {
    final boolean light = variant.equals("a");
    final String shell = light ? SHELL_STONE : SHELL_DEEP;
    final Template t = new Template(path, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, shell);
    t.air(1, 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 1, D - 2, light ? "polished_andesite" : "polished_deepslate");
    VaultFixtures.seed(t, 0, 2, 5, "east", "gold", 2, 3);
    t.air(0, 3, 5, 0, 4, 6);
    t.air(0, 2, 6, 0, 2, 6);
    final String pillar = light ? "stone_bricks" : "deepslate_bricks";
    for (final int x : new int[] {4, 9}) {
      for (final int z : new int[] {2, 9}) {
        t.fill(x, 2, z, x, 4, z, pillar);
        t.set(x, 5, z, pillar);
      }
    }
    t.fill(1, 1, 5, 12, 1, 6, "smooth_stone");
    if (light) {
      stoneBoxes(t);
    } else {
      deepBoxes(t);
    }
    VaultFixtures.crewBox(t, 5, 2, 1, "south");
    for (final int[] lantern : new int[][] {{2, 3}, {2, 8}}) {
      t.set(lantern[0], 5, lantern[1], of("lantern", "hanging", "true"));
    }
    t.set(11, 5, 5, of("soul_lantern", "hanging", "true"));
    VaultFixtures.lamp(t, 7, 5, 5);
    Furnishing.lockers(t, 2, 2, 1, 12, 4, 1, "south");
    Furnishing.lockers(t, 2, 2, 10, 12, 4, 10, "north");
    t.jigsaw(
        0,
        1,
        5,
        "west",
        "waystation_room",
        "waystation_room_door",
        Template.EMPTY_POOL,
        shell,
        "aligned",
        "north",
        0);
    return t;
  }

  private static void stoneBoxes(final Template t) {
    VaultFixtures.box(t, 7, 2, 1, "south", "ordinary");
    VaultFixtures.box(t, 7, 2, 10, "north", "ordinary");
    VaultFixtures.box(t, 10, 2, 2, "south", "bonus");
    VaultFixtures.marker(t, 6, 2, 8, "clerk_post");
    t.fill(12, 2, 4, 12, 4, 4, "iron_bars");
    t.fill(12, 2, 7, 12, 4, 7, "iron_bars");
    t.fill(13, 1, 4, 13, 1, 7, "chiseled_stone_bricks");
    VaultFixtures.box(t, 13, 2, 5, "west", "top");
  }

  private static void deepBoxes(final Template t) {
    t.fill(11, 2, 1, 11, 4, 4, "iron_bars");
    t.fill(11, 2, 7, 11, 4, 10, "iron_bars");
    VaultFixtures.box(t, 6, 2, 1, "south", "ordinary");
    VaultFixtures.box(t, 6, 2, 10, "north", "ordinary");
    VaultFixtures.box(t, 10, 2, 10, "north", "bonus");
    VaultFixtures.marker(t, 7, 2, 3, "clerk_post");
    t.fill(12, 1, 3, 13, 1, 8, "chiseled_deepslate");
    VaultFixtures.box(t, 13, 2, 6, "west", "top");
  }
}
