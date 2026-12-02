package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.decor.Roofs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class HallShell {

  static final String ROOF = "waxed_oxidized_cut_copper_stairs";
  static final String ROOF_SLAB = "waxed_oxidized_cut_copper_slab";
  static final String FRONT_DOOR_REASON =
      "the front doors share one space with the inside by design: the pier shutters and the stair"
          + " tunnel are two more ways in";
  static final int X0 = 3;
  static final int X1 = 27;
  static final int Z0 = 3;
  static final int Z1 = 17;

  private HallShell() {}

  static void walls(final Template t, final CustomsPalette p, final String variant) {
    final boolean a = variant.equals("a");
    t.fill(X0, 0, Z0, X1, 1, Z1, p.base());
    t.fill(X0 + 1, 2, Z0 + 1, X1 - 1, 2, Z1 - 1, p.wood());
    t.fill(X0, 2, Z0, X1, 9, Z1, a ? p.wall() : p.wood());
    t.air(X0 + 1, 3, Z0 + 1, X1 - 1, 9, Z1 - 1);
    t.fill(X0 + 1, 2, Z0 + 1, X1 - 1, 2, Z1 - 1, p.wood());
    for (final int y : new int[] {2, 9}) {
      t.fill(X0, y, Z0, X1, y, Z0, p.base());
      t.fill(X0, y, Z1, X1, y, Z1, p.base());
      t.fill(X0, y, Z0, X0, y, Z1, p.base());
      t.fill(X1, y, Z0, X1, y, Z1, p.base());
    }
    final String post = a ? p.base() : of(p.log(), "axis", "y");
    for (int x = X0; x <= X1; x += 6) {
      t.fill(x, 3, Z0, x, 8, Z0, post);
      t.fill(x, 3, Z1, x, 8, Z1, post);
    }
    for (final int z : new int[] {Z0, Z1}) {
      for (int x = X0 + 3; x < X1; x += 6) {
        if (x != 15) {
          t.fill(x - 1, 5, z, x + 1, 7, z, of("glass_pane"));
        }
      }
    }
  }

  static void roof(final Template t, final CustomsPalette p, final String variant) {
    Roofs.gableX(
        t, X0, X1, Z0, Z1, 10, ROOF, ROOF_SLAB, variant.equals("a") ? p.base() : p.wood(), null, 1);
    for (int x = X0 + 3; x < X1; x += 6) {
      t.fill(x, 10, Z0 + 1, x, 10, Z1 - 1, of(p.log(), "axis", "z"));
      t.set(x, 9, 10, of("chain", "axis", "y"));
      t.set(x, 8, 10, of("lantern", "hanging", "true"));
    }
  }

  static void frontDoors(final Template t, final CustomsPalette p) {
    t.fill(13, 3, Z1, 18, 6, Z1, p.base());
    t.air(15, 3, Z1, 16, 4, Z1);
    Doors.pair(t, 15, 3, Z1, p.door(), "north");
    for (final int x : new int[] {15, 16}) {
      t.exempt(x, 3, Z1, "DOOR_SAME_SPACE", FRONT_DOOR_REASON);
    }
    t.fill(13, 1, Z1 + 1, 18, 2, Z1 + 1, p.base());
    t.fill(13, 1, Z1 + 2, 18, 1, Z1 + 2, p.base());
    t.fill(13, 2, Z1 + 2, 18, 2, Z1 + 2, of(p.baseStairs(), "facing", "north", "half", "bottom"));
    t.fill(13, 0, Z1 + 3, 18, 0, Z1 + 3, p.base());
    t.fill(13, 1, Z1 + 3, 18, 1, Z1 + 3, of(p.baseStairs(), "facing", "north", "half", "bottom"));
  }

  static void pierShutters(final Template t, final CustomsPalette p) {
    t.air(13, 3, Z0, 17, 6, Z0);
    t.fill(12, 3, Z0, 12, 7, Z0, p.base());
    t.fill(18, 3, Z0, 18, 7, Z0, p.base());
    t.fill(12, 7, Z0, 18, 7, Z0, p.base());
    for (int x = 13; x < 18; x++) {
      for (int y = 3; y < 7; y++) {
        VaultFixtures.shutter(t, x, y, Z0, "north");
      }
    }
  }

  static void pierJigsaw(final Template t, final CustomsPalette p) {
    t.jigsaw(
        15,
        2,
        0,
        "north",
        "customs_pier",
        "customs_pier",
        NAMESPACE + "vault/customs_house/pier",
        p.base(),
        "aligned",
        "north",
        0);
  }
}
