package com.grahambartley.moredoors.tools.structures.vaults.treasury;

import static com.grahambartley.moredoors.tools.structures.template.BlockState.of;

import com.grahambartley.moredoors.tools.structures.template.Template;

final class Towers {

  private Towers() {}

  static void tower(
      final Template t, final int cx, final int cz, final int r, final int y0, final int y1) {
    tower(t, cx, cz, r, y0, y1, true);
  }

  static void tower(
      final Template t,
      final int cx,
      final int cz,
      final int r,
      final int y0,
      final int y1,
      final boolean spire) {
    footing(t, cx, cz, r, y0);
    shaft(t, cx, cz, r, y0, y1);
    for (final Octagon.Column c : Octagon.around(cx, cz, r + 1)) {
      Bounded.put(t, c.x(), y1 + 1, c.z(), of("polished_blackstone_slab", "type", "bottom"));
    }
    if (spire) {
      spire(t, cx, cz, r, y1 + 2);
    }
  }

  private static void footing(
      final Template t, final int cx, final int cz, final int r, final int y0) {
    for (int k = 0; k < 4; k++) {
      final int y = y0 - 4 + k;
      for (final Octagon.Column c : Octagon.around(cx, cz, Math.max(r - 3 + k, 1))) {
        if (t.inside(c.x(), y, c.z())) {
          TreasuryStone.put(t, c.x(), y, c.z());
        }
      }
    }
  }

  private static void shaft(
      final Template t, final int cx, final int cz, final int r, final int y0, final int y1) {
    for (int y = y0; y <= y1; y++) {
      final boolean trim = Math.floorMod(y - y0, 9) == 8;
      for (final Octagon.Column c : Octagon.around(cx, cz, r)) {
        if (t.inside(c.x(), y, c.z())) {
          t.set(
              c.x(),
              y,
              c.z(),
              trim ? of("polished_basalt", "axis", "y") : TreasuryStone.at(c.x(), y, c.z()));
        }
      }
    }
    for (final int[] d : new int[][] {{r, 0}, {-r, 0}, {0, r}, {0, -r}}) {
      for (int y = y0 + 3; y < y1 - 2; y += 9) {
        for (int k = 0; k < 3; k++) {
          Bounded.put(t, cx + d[0], y + k, cz + d[1], "iron_bars");
        }
        Bounded.put(t, cx + d[0], y + 3, cz + d[1], "shroomlight");
      }
    }
  }

  private static void spire(final Template t, final int cx, final int cz, final int r, int y) {
    for (int rr = r; rr > 0; rr--) {
      for (final Octagon.Column c : Octagon.around(cx, cz, rr)) {
        Bounded.put(t, c.x(), y, c.z(), rr % 2 != 0 ? "blackstone" : "polished_blackstone_bricks");
        Bounded.put(t, c.x(), y + 1, c.z(), rr == 1 ? "gilded_blackstone" : "blackstone");
      }
      y += 2;
    }
    for (int k = 0; k < 3; k++) {
      Bounded.put(t, cx, y + k, cz, k == 0 ? "gilded_blackstone" : "polished_blackstone_wall");
    }
  }
}
