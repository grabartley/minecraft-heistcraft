package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CoalRamp {

  static final int W = 17;
  static final int H = 17;
  static final int D = 9;
  static final int TOP = 12;
  static final int LAST = 11;
  static final int END = W - 1;
  static final int ZL = 2;
  static final int ZR = 6;
  static final int ZC = 4;

  private CoalRamp() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/bank/coal_ramp_" + variant, W, H, D);
    ramp(t);
    yard(t, variant);
    t.jigsaw(
        0,
        2,
        ZC,
        "west",
        "bank_ramp",
        "bank_coal_ramp",
        "minecraft:empty",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
    return t;
  }

  private static void ramp(final Template t) {
    t.fill(0, 2, ZL, 1, 7, ZR, "stone_bricks");
    t.air(0, 3, ZL + 1, 1, 6, ZR - 1);
    t.fill(0, 2, ZL + 1, 1, 2, ZR - 1, "cobblestone");
    for (int k = 0; k < TOP - 2; k++) {
      final int x = 2 + k;
      final int y = 3 + k;
      t.fill(x, 2, ZL, x, y - 1, ZR, "stone_bricks");
      for (int z = ZL + 1; z < ZR; z++) {
        t.set(
            x,
            y,
            z,
            of("stone_brick_stairs", "facing", "east", "half", "bottom", "shape", "straight"));
      }
      final boolean roofed = k < 4;
      for (final int z : new int[] {ZL, ZR}) {
        t.fill(x, y, z, x, roofed ? y + 5 : TOP + 3, z, "stone_bricks");
      }
      t.air(x, y + 1, ZL + 1, x, y + 4, ZR - 1);
      if (roofed) {
        t.fill(x, y + 5, ZL + 1, x, y + 5, ZR - 1, "stone_bricks");
      }
    }
  }

  private static void yard(final Template t, final String variant) {
    final boolean b = variant.equals("b");
    final int yard = LAST + 1;
    t.fill(yard, 2, 0, END, TOP - 1, D - 1, "stone_bricks");
    t.fill(yard, TOP, 1, END, TOP, D - 2, "cobblestone");
    for (int x = yard + 1; x <= END; x++) {
      for (int z = 1; z < D - 1; z++) {
        if ((x * 3 + z * 5 + (b ? 1 : 0)) % 7 == 0) {
          t.set(x, TOP, z, "coal_block");
        } else if ((x + z) % 4 == 0) {
          t.set(x, TOP, z, "gravel");
        }
      }
    }
    t.fill(yard, TOP, 0, yard, TOP + 2, ZL, "stone_bricks");
    t.fill(yard, TOP, ZR, yard, TOP + 2, D - 1, "stone_bricks");
    t.fill(yard, TOP + 1, 0, END, TOP + 2, 0, "stone_bricks");
    t.fill(yard, TOP + 1, D - 1, END, TOP + 2, D - 1, "stone_bricks");
    t.fill(END, TOP + 1, 1, END, TOP + 2, 2, "stone_bricks");
    t.fill(END, TOP + 1, D - 3, END, TOP + 2, D - 2, "stone_bricks");
    t.air(yard, TOP + 1, ZL + 1, yard, TOP + 3, ZR - 1);
    t.air(END, TOP + 1, 3, END, TOP + 3, 5);
    t.fill(END, TOP + 3, 1, END, TOP + 3, D - 2, "stone_bricks");
    t.fill(END, TOP, 3, END, TOP, 5, "dirt_path");
    for (final int z : new int[] {0, D - 1}) {
      t.set(END - 4, TOP + 3, z, "stone_brick_wall");
      t.set(END - 2, TOP + 3, z, "stone_brick_wall");
    }
    t.set(END - 4, TOP + 4, 0, "lantern");
    final int heapZ = b ? D - 3 : 1;
    t.fill(END - 4, TOP + 1, heapZ, END - 3, TOP + 1, heapZ + 1, "coal_block");
    t.set(END - 4, TOP + 2, heapZ, "coal_block");
    t.set(END - 3, TOP + 1, b ? 2 : 6, "barrel");
    t.set(END, TOP + 1, 4, of("rail", "shape", "east_west"));
    t.set(END - 4, TOP + 1, 4, of("rail", "shape", "east_west"));
    t.set(END - 3, TOP + 1, 4, "hopper");
  }
}
