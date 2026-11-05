package com.grahambartley.moredoors.tools.structures.vaults.bank;

import static com.grahambartley.moredoors.tools.structures.template.BlockState.AIR;

import com.grahambartley.moredoors.tools.structures.template.Pos;
import com.grahambartley.moredoors.tools.structures.template.Template;

final class Approach {

  static final int FORECOURT_Z = 24;
  static final int CUT = 6;
  static final int TOP = 11;

  private Approach() {}

  static void cut(final Template t) {
    final int d = t.sizeZ();
    t.resize(t.sizeX(), t.sizeY(), d + CUT);
    for (int z = FORECOURT_Z; z < d + CUT; z++) {
      final int floor = floor(z, d);
      for (int x = 4; x < 31; x++) {
        for (int y = floor; y < TOP; y++) {
          t.cells().putIfAbsent(new Pos(x, y, z), AIR);
        }
      }
    }
  }

  static int floor(final int z, final int depth) {
    if (z <= depth - 3) {
      return 3;
    }
    if (z == depth - 2) {
      return 2;
    }
    if (z == depth - 1) {
      return 1;
    }
    return 1 + z - depth;
  }
}
