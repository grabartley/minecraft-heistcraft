package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.template.Template;

final class HallShell {

  static final int X0 = 4;
  static final int X1 = 30;
  static final int Z0 = 4;
  static final int Z1 = 23;

  private HallShell() {}

  static void build(final Template t, final BankPalette p) {
    t.fill(X0 - 1, 0, Z0 - 1, X1 + 1, 1, Z1 + 1, p.base());
    t.fill(X0, 2, Z0, X1, 14, Z1, p.wall());
    t.air(X0 + 1, 3, Z0 + 1, X1 - 1, 14, Z1 - 1);
    for (int x = X0 + 1; x < X1; x++) {
      for (int z = Z0 + 1; z < Z1; z++) {
        t.set(x, 2, z, (x + z) % 2 != 0 ? p.smooth() : p.floor2());
      }
    }
    ring(t, 8, X0, X1, Z0, Z1, p.trim());
    t.fill(X0, 14, Z0, X1, 14, Z1, p.smooth());
    t.fill(X0 - 1, 15, Z0 - 1, X1 + 1, 15, Z1 + 1, p.roof());
    ring(t, 15, X0 - 1, X1 + 1, Z0 - 1, Z1 + 1, p.smooth());
    t.air(X0 + 1, 3, Z0 + 1, X1 - 1, 13, Z1 - 1);
    t.fill(X0 + 1, 14, Z0 + 1, X1 - 1, 14, Z1 - 1, p.roof());
    for (int x = X0; x <= X1; x += 4) {
      t.fill(x, 2, Z0, x, 13, Z0, p.pillar());
      t.fill(x, 2, Z1, x, 13, Z1, p.pillar());
    }
    for (int x = X0 + 2; x < X1; x += 4) {
      t.fill(x, 4, Z0, x, 11, Z0, of("glass_pane"));
      t.fill(x, 4, Z1, x, 11, Z1, of("glass_pane"));
    }
    for (int z = Z0 + 2; z < Z1; z += 4) {
      t.fill(X0, 4, z, X0, 7, z, of("glass_pane"));
      t.fill(X1, 4, z, X1, 7, z, of("glass_pane"));
    }
  }

  private static void ring(
      final Template t,
      final int y,
      final int x0,
      final int x1,
      final int z0,
      final int z1,
      final String block) {
    t.fill(x0, y, z0, x1, y, z0, block);
    t.fill(x0, y, z1, x1, y, z1, block);
    t.fill(x0, y, z0, x0, y, z1, block);
    t.fill(x1, y, z0, x1, y, z1, block);
  }
}
