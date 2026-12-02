package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.HallShell.X0;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.HallShell.X1;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.HallShell.Z0;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.HallShell.Z1;

import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class Portico {

  static final String FRONT_DOOR_REASON =
      "the front doors share one space with the inside by design: the roof hatch and the coal"
          + " route are two more ways in";

  private Portico() {}

  static void build(final Template t, final BankPalette p, final String variant) {
    steps(t, p);
    final boolean a = variant.equals("a");
    if (a) {
      pediment(t, p);
    } else {
      parapet(t, p);
    }
    for (int x = X0 + 1; x < X1 - 1; x += 6) {
      if (a) {
        t.set(x, 16, Z0 - 1, of(p.stairs(), "facing", "south", "half", "bottom"));
      }
    }
    frontDoors(t, p);
  }

  private static void steps(final Template t, final BankPalette p) {
    t.fill(X0, 0, Z1 + 1, X1, 1, Z1 + 5, p.base());
    t.fill(X0, 2, Z1 + 1, X1, 2, Z1 + 4, p.smooth());
    t.fill(X0, 0, Z1 + 6, X1, 0, Z1 + 6, p.base());
    final int[] rows = {Z1 + 7, Z1 + 6, Z1 + 5};
    for (int rise = 0; rise < rows.length; rise++) {
      final int z = rows[rise];
      t.fill(X0, rise, z, X1, rise, z, of(p.stairs(), "facing", "north", "half", "bottom"));
      for (int x = X0; x <= X1; x += 4) {
        t.fill(x, 0, z, x, rise, z, p.base());
      }
    }
    for (int x = X0; x <= X1; x += 4) {
      t.fill(x, 3, Z1 + 4, x, 13, Z1 + 4, p.pillar());
      t.set(x, 14, Z1 + 4, p.base());
    }
    t.fill(X0, 14, Z1 + 1, X1, 14, Z1 + 3, p.smooth());
    t.fill(X0, 15, Z1 + 1, X1, 15, Z1 + 4, p.smooth());
    t.fill(X0, 14, Z1 + 4, X1, 14, Z1 + 4, p.trim());
  }

  private static void pediment(final Template t, final BankPalette p) {
    for (int k = 0; k < 14; k++) {
      final int xa = X0 - 1 + k;
      final int xb = X1 + 1 - k;
      if (xa > xb) {
        break;
      }
      final int y = 16 + k / 2;
      t.fill(xa, y, Z1 + 4, xb, y, Z1 + 4, p.smooth());
      t.set(xa, y + 1, Z1 + 4, of(p.stairs(), "facing", "east", "half", "bottom"));
      t.set(xb, y + 1, Z1 + 4, of(p.stairs(), "facing", "west", "half", "bottom"));
    }
    t.set(17, 20, Z1 + 5, of("black_wall_banner", "facing", "south"));
  }

  private static void parapet(final Template t, final BankPalette p) {
    for (int x = X0 - 1; x < X1 + 2; x++) {
      for (final int z : new int[] {Z0 - 1, Z1 + 4}) {
        t.set(x, 16, z, x % 2 != 0 ? p.smooth() : p.trim());
      }
    }
    for (int z = Z0; z < Z1 + 4; z++) {
      t.set(X0 - 1, 16, z, z % 2 != 0 ? p.smooth() : p.trim());
      t.set(X1 + 1, 16, z, z % 2 != 0 ? p.smooth() : p.trim());
    }
    t.fill(14, 16, 8, 20, 18, 18, p.wall());
    t.fill(15, 16, 9, 19, 18, 17, of("glass"));
    t.fill(14, 19, 8, 20, 19, 18, p.smooth());
  }

  private static void frontDoors(final Template t, final BankPalette p) {
    t.air(17, 3, Z1, 18, 7, Z1);
    t.fill(16, 3, Z1, 16, 8, Z1, p.pillar());
    t.fill(19, 3, Z1, 19, 8, Z1, p.pillar());
    t.fill(16, 8, Z1, 19, 8, Z1, p.trim());
    t.fill(17, 5, Z1, 18, 5, Z1, p.trim());
    t.fill(17, 6, Z1, 18, 7, Z1, of("glass_pane"));
    Doors.pair(t, 17, 3, Z1, p.door(), "north");
    for (final int x : new int[] {17, 18}) {
      t.exempt(x, 3, Z1, "DOOR_SAME_SPACE", FRONT_DOOR_REASON);
    }
  }
}
