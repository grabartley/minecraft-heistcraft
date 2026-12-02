package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Ramparts {

  static final String WALL = "blackstone_wall";
  static final String BRICK_WALL = "polished_blackstone_brick_wall";
  static final String REASON =
      "a rail along a deck edge over the lava sea, which Nether terrain can rise to meet on a"
          + " real site";

  private Ramparts() {}

  static void rail(final Template t, final int x, final int y, final int z) {
    rail(t, x, y, z, WALL);
  }

  static void rail(final Template t, final int x, final int y, final int z, final String block) {
    Bounded.put(t, x, y, z, block);
    t.exempt(x, y, z, "BARRIER_NO_REASON", REASON);
  }

  static void battlements(
      final Template t, final int x0, final int x1, final int z0, final int z1, final int y) {
    for (int x = x0; x <= x1; x++) {
      for (final int z : new int[] {z0, z1}) {
        if ((x - x0) % 2 == 0) {
          rail(t, x, y, z, BRICK_WALL);
        }
      }
    }
    for (int z = z0; z <= z1; z++) {
      for (final int x : new int[] {x0, x1}) {
        if ((z - z0) % 2 == 0) {
          rail(t, x, y, z, BRICK_WALL);
        }
      }
    }
  }
}
