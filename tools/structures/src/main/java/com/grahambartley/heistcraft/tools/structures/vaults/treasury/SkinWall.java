package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.TreasuryLayout.SKIN_DROP;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class SkinWall {

  static final int BASE = SKIN_DROP;
  static final int TOP = BASE + 23;

  private SkinWall() {}

  static void face(final Template t, final int length) {
    for (int x = 0; x < length; x++) {
      for (int y = BASE - 2; y <= TOP; y++) {
        for (final int z : new int[] {0, 1}) {
          t.set(x, y, z, TreasuryStone.at(x, y, z));
        }
      }
    }
    for (int k = 1; k < SKIN_DROP - 2; k++) {
      for (int x = 0; x < length; x++) {
        if (k % 2 == 1 || x % 3 == 0) {
          t.set(x, BASE - 2 - k, 0, TreasuryStone.at(x, BASE - 2 - k, 0));
        }
      }
    }
    for (int x = 0; x < length; x++) {
      for (final int y : new int[] {BASE + 7, BASE + 16}) {
        t.set(x, y, 1, of("polished_basalt", "axis", "x"));
      }
      t.set(x, TOP, 2, of("polished_blackstone_brick_stairs", "facing", "north", "half", "top"));
    }
    Ramparts.battlements(t, 0, length - 1, 2, 2, TOP + 1);
    for (int x = 0; x < length; x++) {
      for (final int z : new int[] {0, 1}) {
        if (x % 2 == 0) {
          Ramparts.rail(t, x, TOP + 1, z, Ramparts.BRICK_WALL);
        }
      }
    }
  }

  static void baySlits(final Template t, final int x) {
    for (final int y0 : new int[] {BASE + 3, BASE + 10}) {
      t.fill(x, y0, 1, x, y0 + 3, 1, "iron_bars");
      t.set(x, y0 + 4, 1, "shroomlight");
      t.set(x, y0 + 3, 0, "shroomlight");
    }
  }
}
