package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import java.util.ArrayList;
import java.util.List;

final class Octagon {

  record Column(int x, int z) {}

  private Octagon() {}

  static List<Column> around(final int cx, final int cz, final int r) {
    final List<Column> out = new ArrayList<>();
    for (int dx = -r; dx <= r; dx++) {
      for (int dz = -r; dz <= r; dz++) {
        if (Math.abs(dx) + Math.abs(dz) <= r + Math.floorDiv(r, 2)) {
          out.add(new Column(cx + dx, cz + dz));
        }
      }
    }
    return out;
  }
}
