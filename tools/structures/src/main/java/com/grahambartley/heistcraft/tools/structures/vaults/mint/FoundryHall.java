package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class FoundryHall {

  static final int W = 41;
  static final int H = 17;
  static final int D = 25;
  static final String WALL = "deepslate_bricks";
  private static final int CHANNEL = 12;

  private FoundryHall() {}

  static void shell(final Template t) {
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, WALL);
    t.air(1, 2, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 1, D - 2, "polished_deepslate");
    t.fill(1, 1, 11, W - 2, 1, 13, "stone_bricks");
    for (int x = 5; x < W - 2; x += 8) {
      for (final int z : new int[] {6, 18}) {
        t.fill(x, 2, z, x, H - 2, z, "polished_blackstone_bricks");
      }
      t.fill(x, H - 2, 1, x, H - 2, D - 2, "polished_blackstone_bricks");
    }
  }

  static void furnaces(final Template t) {
    for (int x = 3; x < W - 3; x++) {
      if (x % 8 == 5) {
        continue;
      }
      if (x % 4 == 1 || x % 4 == 3) {
        t.set(x, 2, 1, of("blast_furnace", "facing", "south", "lit", "true"));
        t.set(x, 2, D - 2, of("blast_furnace", "facing", "north", "lit", "true"));
        t.set(x, 3, 1, "polished_blackstone_bricks");
        t.set(x, 3, D - 2, "polished_blackstone_bricks");
      } else {
        t.set(x, 2, 1, "magma_block");
        t.set(x, 2, D - 2, "magma_block");
      }
    }
  }

  static void lavaChannel(final Template t) {
    final int y = CHANNEL;
    t.fill(1, y, 11, W - 2, y, 13, "polished_blackstone_bricks");
    t.fill(1, y + 1, 11, W - 2, y + 1, 11, "polished_blackstone_bricks");
    t.fill(1, y + 1, 13, W - 2, y + 1, 13, "polished_blackstone_bricks");
    t.fill(1, y + 1, 12, W - 2, y + 1, 12, "lava");
    for (int x = 6; x < W - 2; x += 4) {
      t.fill(x, y - 1, 12, x, y - 1, 12, of("chain", "axis", "y"));
      t.set(x, y - 2, 12, of("lava_cauldron"));
    }
  }

  static void catwalk(final Template t) {
    t.fill(1, 8, 8, W - 2, 8, 9, of("polished_blackstone_slab", "type", "top"));
    Furnishing.onlyAir(t, 1, 8, 6, W - 2, 8, 7, of("polished_blackstone_slab", "type", "top"));
    t.fill(1, 9, 9, W - 2, 9, 9, "iron_bars");
    for (final int x : new int[] {9, 17, 25, 33}) {
      t.set(x, 7, 7, of("lantern", "hanging", "true"));
    }
  }

  static void officeStair(final Template t) {
    for (int k = 0; k < 7; k++) {
      final int x = 22 + k;
      if (k != 0) {
        t.fill(x, 2, 4, x, 1 + k, 5, WALL);
      }
      t.fill(
          x,
          2 + k,
          4,
          x,
          2 + k,
          5,
          of(
              "polished_blackstone_brick_stairs",
              "facing",
              "east",
              "half",
              "bottom",
              "shape",
              "straight"));
    }
  }

  static void soot(final Template t) {
    for (int x = 2; x < W - 2; x++) {
      for (final int z : new int[] {2, 3, D - 4, D - 3}) {
        if ((x * 31 + z * 17) % 7 < 3) {
          t.set(x, 1, z, "blackstone");
        }
      }
      for (int y = 4; y < 8; y++) {
        for (final int z : new int[] {0, D - 1}) {
          if ((x * 7 + y * 13) % 5 == 0) {
            t.set(x, y, z, "blackstone");
          }
        }
      }
    }
    for (final int[] cell :
        new int[][] {{12, 15}, {13, 15}, {16, 19}, {15, 19}, {12, 19}, {25, 14}, {25, 15}}) {
      t.set(cell[0], 1, cell[1], "smooth_basalt");
    }
  }
}
