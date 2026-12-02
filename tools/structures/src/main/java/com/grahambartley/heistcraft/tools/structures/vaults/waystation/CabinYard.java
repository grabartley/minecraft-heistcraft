package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CabinYard {

  static final int BELL_X = 2;
  static final int BELL_Z = 8;

  private CabinYard() {}

  static void build(final Template t, final WaystationPalette p, final int width) {
    for (int x = 0; x < width; x++) {
      for (final int z : new int[] {2, 3}) {
        t.set(x, 0, z, of(p.path()));
      }
    }
    for (int x = 4; x < width - 4; x++) {
      t.set(x, 0, 4, of(p.yard()));
      t.set(x, 0, 5, of(p.yard()));
    }
    t.set(5, 1, 1, of(p.log(), "axis", "y"));
    t.set(5, 2, 1, of(p.log(), "axis", "y"));
    t.set(5, 3, 1, of("lantern", "hanging", "false"));
    belfry(t, p, BELL_X, BELL_Z);
  }

  private static void belfry(
      final Template t, final WaystationPalette p, final int gx, final int gz) {
    t.fill(gx, 0, gz - 1, gx + 2, 0, gz + 1, of(p.base()));
    t.fill(gx, 1, gz - 1, gx, 4, gz - 1, of(p.log(), "axis", "y"));
    t.fill(gx, 1, gz + 1, gx, 4, gz + 1, of(p.log(), "axis", "y"));
    t.fill(gx, 5, gz - 1, gx, 5, gz + 1, of(p.log(), "axis", "z"));
    t.set(gx, 4, gz - 2, of(p.trap(), "facing", "north", "half", "top", "open", "true"));
    VaultFixtures.bell(t, gx, 4, gz, "east", "ceiling");
    VaultFixtures.bellPull(t, new Pos(gx, 4, gz - 1), gx, 2, gz - 2, "north", 5);
    t.set(gx + 2, 1, gz, of("hay_block", "axis", "x"));
    t.set(gx + 2, 1, gz + 1, "barrel");
  }
}
