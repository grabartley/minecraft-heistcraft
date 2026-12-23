package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class ReserveVaultRoom {

  static final String SHELL = NAMESPACE + "reinforced_sculk_deepslate";
  static final int W = 25;
  static final int H = 12;
  static final int D = 23;
  private static final int[][] PILLARS = {{6, 6}, {6, 16}, {18, 6}, {18, 16}, {12, 6}, {12, 16}};
  private static final int[][] CAPS = {{6, 6}, {6, 16}, {12, 6}, {12, 16}, {18, 6}, {18, 16}};

  private ReserveVaultRoom() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/deep_reserve/vault_room_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL);
    t.air(1, 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 2, D - 2, "lava");
    t.fill(4, 2, 4, W - 5, 2, D - 5, "deepslate_tiles");
    t.fill(4, 1, 4, W - 5, 1, D - 5, "lava");
    t.fill(1, 2, 10, 4, 2, 12, "polished_deepslate");
    t.fill(1, 1, 10, 4, 1, 12, "polished_deepslate");
    doorway(t);
    for (final int[] pillar : PILLARS) {
      t.fill(
          pillar[0],
          3,
          pillar[1],
          pillar[0],
          H - 2,
          pillar[1],
          variant.equals("a") ? "polished_deepslate" : "deepslate_bricks");
    }
    sources(t);
    boxes(t);
    lights(t);
    t.fill(16, 3, 4, 19, 5, 4, "iron_bars");
    t.fill(16, 3, 18, 19, 5, 18, "iron_bars");
    t.jigsaw(
        0,
        2,
        11,
        "west",
        "reserve_room",
        "reserve_door",
        "minecraft:empty",
        SHELL,
        "aligned",
        "north",
        0);
    return t;
  }

  private static void doorway(final Template t) {
    VaultFixtures.seed(t, 0, 3, 10, "east", "diamond", 3, 4);
    for (int y = 3; y < 7; y++) {
      for (int z = 10; z < 13; z++) {
        if (y != 3 || z != 10) {
          t.set(0, y, z, AIR);
        }
      }
    }
  }

  private static void sources(final Template t) {
    for (final int[] source : new int[][] {{8, 11}, {14, 8}, {14, 14}, {19, 11}}) {
      t.set(source[0], 1, source[1], "deepslate_bricks");
      t.set(source[0], 2, source[1], "iron_bars");
      VaultFixtures.marker(t, source[0], 3, source[1], "fluid_source");
    }
  }

  private static void boxes(final Template t) {
    VaultFixtures.box(t, 8, 3, 5, "south");
    VaultFixtures.box(t, 8, 3, 17, "north");
    VaultFixtures.box(t, 15, 3, 5, "south");
    VaultFixtures.box(t, 15, 3, 17, "north");
    VaultFixtures.box(t, 10, 3, 5, "south", "bonus");
    t.fill(20, 3, 8, 20, 5, 10, "iron_bars");
    t.fill(20, 3, 12, 20, 5, 14, "iron_bars");
    VaultFixtures.box(t, 20, 3, 11, "west", "top");
    VaultFixtures.crewBox(t, 9, 3, 15, "north");
  }

  private static void lights(final Template t) {
    for (final int[] lantern : new int[][] {{9, 11}, {16, 11}}) {
      t.set(lantern[0], H - 2, lantern[1], of("soul_lantern", "hanging", "true"));
    }
    VaultFixtures.highLamp(t, 13, H - 2, 11);
    for (final int[] cap : CAPS) {
      t.set(cap[0], 3, cap[1], "chiseled_deepslate");
      t.set(cap[0], H - 2, cap[1], "chiseled_deepslate");
    }
  }
}
