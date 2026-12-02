package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class ChainRig {

  private ChainRig() {}

  static void heavyChain(final Template t, final int cx, final int cz, final int y0, final int y1) {
    int flip = 0;
    for (int y = y0; y <= y1; y += 3) {
      for (int row = 0; row < 5; row++) {
        final boolean cap = row == 0 || row == 4;
        for (final int a : new int[] {-1, 0, 1}) {
          if (cap || a != 0) {
            final int x = flip == 0 ? cx + a : cx;
            final int z = flip == 0 ? cz : cz + a;
            final int yy = y + row;
            if (t.inside(x, yy, z) && yy <= y1 && free(t.get(x, yy, z))) {
              final String axis = !cap ? "y" : flip == 0 ? "x" : "z";
              t.set(x, yy, z, of("chain", "axis", axis));
            }
          }
        }
      }
      flip ^= 1;
    }
  }

  static void anchor(final Template t, final int cx, final int cz, final int y) {
    for (int dx = -3; dx < 4; dx++) {
      for (int dz = -3; dz < 4; dz++) {
        for (int dy = 0; dy < 5; dy++) {
          if (Math.abs(dx) + Math.abs(dz) <= 4 + Math.floorDiv(dy, 2)) {
            TreasuryStone.put(t, cx + dx, y + dy, cz + dz);
          }
        }
      }
    }
    for (int dx = -2; dx < 3; dx++) {
      Bounded.put(t, cx + dx, y - 1, cz, "gilded_blackstone");
      Bounded.put(t, cx, y - 1, cz + dx, "gilded_blackstone");
    }
  }

  static void beam(final Template t, final int x0, final int x1, final int z, final int y) {
    for (int x = x0; x <= x1; x++) {
      for (int dz = -2; dz < 3; dz++) {
        for (int dy = 0; dy < 4; dy++) {
          final boolean light = Math.floorMod(x, 9) == 0 && Math.abs(dz) == 2 && dy == 1;
          Bounded.put(
              t, x, y + dy, z + dz, light ? "shroomlight" : TreasuryStone.at(x, y + dy, z + dz));
        }
      }
    }
  }

  private static boolean free(final String state) {
    return state == null || AIR.equals(state);
  }
}
