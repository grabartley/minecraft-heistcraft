package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Keels {

  private Keels() {}

  static void hullKeel(
      final Template t,
      final int x0,
      final int x1,
      final int z0,
      final int z1,
      final int ytop,
      final int rows) {
    int inset = 0;
    for (int i = 0; i < rows; i++) {
      final int y = ytop - i;
      if (x0 + inset > x1 - inset || z0 + inset > z1 - inset) {
        break;
      }
      for (int x = x0 + inset; x <= x1 - inset; x++) {
        for (int z = z0 + inset; z <= z1 - inset; z++) {
          final boolean edge =
              x == x0 + inset || x == x1 - inset || z == z0 + inset || z == z1 - inset;
          t.set(
              x,
              y,
              z,
              edge && Math.floorMod(x + z, 6) == 0
                  ? of("polished_basalt", "axis", "y")
                  : TreasuryStone.at(x, y, z));
        }
      }
      inset += i % 3 == 1 ? 2 : 1;
    }
    fin(t, Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), ytop - rows - 2);
  }

  private static void fin(final Template t, final int cx, final int cz, final int bottom) {
    for (int y = bottom; y < bottom + 5; y++) {
      for (int k = 0; k < Math.max(0, y - bottom); k++) {
        for (final int[] d : new int[][] {{k, 0}, {-k, 0}, {0, k}, {0, -k}}) {
          Bounded.put(t, cx + d[0], y, cz + d[1], k == 0 ? "gilded_blackstone" : "blackstone");
        }
      }
      Bounded.put(t, cx, y, cz, "gilded_blackstone");
    }
  }
}
