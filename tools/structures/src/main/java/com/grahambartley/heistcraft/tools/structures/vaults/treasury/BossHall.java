package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;

final class BossHall {

  private BossHall() {}

  static void walls(final Template t, final int w, final int h) {
    for (final int x : new int[] {1, w - 2}) {
      final String facing = x == 1 ? "east" : "west";
      for (int z = 7; z < 26; z += 6) {
        t.fill(x, 9, z, x, h - 3, z, of("polished_basalt", "axis", "y"));
        t.set(x, h - 2, z, "gilded_blackstone");
      }
      Furnishing.wallRack(
          t, 8, 12, 9, x, facing, List.of("coin_tray", "ledger_stack", "decorated_pot"));
      Furnishing.wallRack(t, 20, 24, 9, x, facing, List.of("ledger_stack", "coin_tray"));
    }
  }

  static void auditBenches(final Template t) {
    for (final int[] span : new int[][] {{6, 12}, {20, 26}}) {
      t.fill(span[0], 9, 1, span[1], 9, 1, of("polished_blackstone_slab", "type", "top"));
      for (int x = span[0]; x <= span[1]; x++) {
        Furnishing.decor(t, x, 10, 1, x % 3 != 0 ? "ledger_stack" : "coin_tray", "south");
        if (x % 2 == 0) {
          t.set(x, 9, 2, of("polished_blackstone_stairs", "facing", "south", "half", "bottom"));
        }
      }
    }
  }
}
