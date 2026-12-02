package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class BankShafts {

  static final int LX = 6;
  static final int LZ = 3;
  static final int OX = 20;
  static final int OZ = 5;
  static final int SX = 8;
  static final int SZ = 6;
  static final int RING = 12;

  private BankShafts() {}

  static void shaftWell(final Template t, final int ox, final int oz, final int y0, final int y1) {
    t.fill(ox, y0, oz, ox + 4, y1, oz + 4, "smooth_stone");
    t.air(ox + 1, y0, oz + 1, ox + 3, y1, oz + 3);
    for (int y = y0; y <= y1; y++) {
      t.set(ox + 1, y, oz + 2, of("ladder", "facing", "east"));
      t.set(ox + 3, y, oz + 2, of("chain", "axis", "y"));
      t.set(ox + 2, y, oz + 3, of("chain", "axis", "y"));
    }
  }

  static void cageRow(final Template t, final int x, final int y0, final int z0, final int z1) {
    for (int z = z0; z <= z1; z++) {
      for (int y = y0; y < y0 + 3; y++) {
        VaultFixtures.marker(t, x, y, z, "cage");
      }
    }
  }

  static boolean inShaft(final int x, final int z) {
    return SX <= x && x <= SX + 4 && SZ <= z && z <= SZ + 4;
  }
}
