package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.MC;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class TreasuryStone {

  private TreasuryStone() {}

  static String at(final int x, final int y, final int z) {
    final long h = Math.floorMod(x * 73856093L ^ y * 19349663L ^ z * 83492791L, 100L);
    if (h < 12) {
      return MC + "cracked_polished_blackstone_bricks";
    }
    if (h < 24) {
      return MC + "blackstone";
    }
    if (h < 34) {
      return MC + "polished_blackstone";
    }
    if (h < 37) {
      return MC + "gilded_blackstone";
    }
    return MC + TreasuryLayout.BRICKS;
  }

  static void paint(final Template t, final Iterable<Pos> cells) {
    for (final Pos cell : cells) {
      t.set(cell.x(), cell.y(), cell.z(), at(cell.x(), cell.y(), cell.z()));
    }
  }

  static void put(final Template t, final int x, final int y, final int z) {
    Bounded.put(t, x, y, z, at(x, y, z));
  }
}
