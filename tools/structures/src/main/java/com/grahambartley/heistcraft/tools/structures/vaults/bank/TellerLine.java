package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.HallShell.X0;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.HallShell.X1;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class TellerLine {

  static final int Z = 14;
  static final int[] COLUMNS = {9, 14, 20, 25};
  static final int[] WINDOWS = {7, 12, 22, 27};

  private TellerLine() {}

  static void build(final Template t, final BankPalette p) {
    final int z = Z;
    t.fill(X0 + 1, 3, z, X1 - 1, 3, z, of(p.slab(), "type", "top"));
    t.fill(X0 + 1, 4, z, X1 - 1, 5, z, "iron_bars");
    t.fill(X0 + 1, 6, z, X1 - 1, 6, z, p.trim());
    t.fill(X0 + 1, 7, z, X1 - 1, 7, z, p.wall());
    t.air(16, 3, z, 18, 6, z);
    for (final int x : COLUMNS) {
      t.fill(x, 3, z, x, 5, z, p.pillar());
      t.fill(x, 3, z - 1, x, 5, z - 1, "iron_bars");
    }
    for (final int x : WINDOWS) {
      t.set(x, 4, z, AIR);
      t.set(x, 3, z - 1, of("dark_oak_stairs", "facing", "north", "half", "bottom"));
      t.set(x, 3, z + 1, of("dark_oak_stairs", "facing", "south", "half", "bottom"));
    }
    for (final int x : WINDOWS) {
      Furnishing.decor(t, x, 4, z, "teller_grille", "south");
    }
    desks(t, p);
    for (final int x : WINDOWS) {
      VaultFixtures.marker(t, x, 3, 12, "clerk_post");
    }
    t.fill(X0 + 1, 8, z, X1 - 1, 13, z, p.wall());
    t.air(16, 7, z, 18, 11, z);
    t.fill(15, 7, z, 15, 12, z, p.pillar());
    t.fill(19, 7, z, 19, 12, z, p.pillar());
    t.fill(16, 12, z, 18, 12, z, p.trim());
  }

  private static void desks(final Template t, final BankPalette p) {
    final int[] xs = {8, 13, 23, 26};
    final String[] wares = {"coin_tray", "ledger_stack", "coin_tray", "coin_tray"};
    for (int i = 0; i < xs.length; i++) {
      t.set(xs[i], 3, 13, of(p.slab(), "type", "top"));
      Furnishing.decor(t, xs[i], 4, 13, wares[i], "north");
    }
  }
}
