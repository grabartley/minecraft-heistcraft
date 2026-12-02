package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Buttresses {

  private Buttresses() {}

  static void buttress(
      final Template t,
      final int fx,
      final int fz,
      final int ox,
      final int oz,
      final int lx,
      final int lz,
      final int y0,
      final int y1) {
    for (int y = y0; y <= y1; y++) {
      final int depth = 1 + Math.min(3, Math.floorDiv(y1 - y, 4));
      for (final int lat : new int[] {-1, 0, 1}) {
        for (int k = 1; k < depth + (lat != 0 ? 0 : 1); k++) {
          TreasuryStone.put(t, fx + ox * k + lx * lat, y, fz + oz * k + lz * lat);
        }
      }
    }
    for (int k = 1; k < 5; k++) {
      TreasuryStone.put(t, fx + ox * k, y0 - k, fz + oz * k);
    }
    Bounded.put(
        t,
        fx + ox,
        y1 + 1,
        fz + oz,
        of("polished_blackstone_brick_stairs", "facing", facing(ox, oz), "half", "bottom"));
  }

  static String facing(final int ox, final int oz) {
    if (ox == 1 && oz == 0) {
      return "west";
    }
    if (ox == -1 && oz == 0) {
      return "east";
    }
    if (ox == 0 && oz == 1) {
      return "north";
    }
    if (ox == 0 && oz == -1) {
      return "south";
    }
    throw new IllegalArgumentException("No buttress faces " + ox + "," + oz);
  }
}
