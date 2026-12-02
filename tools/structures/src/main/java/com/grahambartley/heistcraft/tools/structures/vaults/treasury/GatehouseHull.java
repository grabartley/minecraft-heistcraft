package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.DECK;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HX0;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HX1;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HZ0;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.HZ1;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.ROOF;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.W;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.GatehouseGrid.z;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.ArrayList;
import java.util.List;

final class GatehouseHull {

  private GatehouseHull() {}

  static void build(final Template t) {
    Keels.hullKeel(t, HX0 - 1, HX1 + 1, HZ0 - 1, HZ1, DECK - 1, 12);
    t.fill(HX0, DECK, HZ0, HX1, DECK, HZ1, "polished_blackstone");
    walls(t);
    t.air(HX0 + 1, DECK + 1, HZ0 + 1, HX1 - 1, ROOF - 1, HZ1 - 1);
    t.fill(HX0 + 1, ROOF, HZ0 + 1, HX1 - 1, ROOF, HZ1 - 1, "polished_blackstone");
    eaves(t);
    Ramparts.battlements(t, HX0 - 1, HX1 + 1, HZ0 - 1, HZ1, ROOF + 1);
    buttresses(t);
    gates(t);
  }

  private static void walls(final Template t) {
    final List<Pos> longWalls = new ArrayList<>();
    for (int x = HX0; x <= HX1; x++) {
      for (int y = DECK + 1; y <= ROOF; y++) {
        for (final int z : new int[] {HZ0, HZ1}) {
          longWalls.add(new Pos(x, y, z));
        }
      }
    }
    TreasuryStone.paint(t, longWalls);
    final List<Pos> endWalls = new ArrayList<>();
    for (int z = HZ0; z <= HZ1; z++) {
      for (int y = DECK + 1; y <= ROOF; y++) {
        for (final int x : new int[] {HX0, HX1}) {
          endWalls.add(new Pos(x, y, z));
        }
      }
    }
    TreasuryStone.paint(t, endWalls);
  }

  private static void eaves(final Template t) {
    for (int x = HX0; x <= HX1; x++) {
      t.set(x, ROOF - 3, HZ0, of("polished_basalt", "axis", "x"));
      t.set(x, ROOF - 3, HZ1, of("polished_basalt", "axis", "x"));
      t.set(x, ROOF, HZ0 - 1, stair("south"));
    }
    for (int z = HZ0; z <= HZ1; z++) {
      t.set(HX0, ROOF - 3, z, of("polished_basalt", "axis", "z"));
      t.set(HX1, ROOF - 3, z, of("polished_basalt", "axis", "z"));
      t.set(HX0 - 1, ROOF, z, stair("east"));
      t.set(HX1 + 1, ROOF, z, stair("west"));
    }
  }

  private static String stair(final String facing) {
    return of("polished_blackstone_brick_stairs", "facing", facing, "half", "top");
  }

  private static void buttresses(final Template t) {
    for (int x = HX0 + 3; x < HX1; x += 6) {
      Buttresses.buttress(t, x, HZ0, 0, -1, 1, 0, DECK + 1, ROOF - 2);
      final int sx = x + 3;
      if (sx < HX1) {
        slit(t, sx, HZ0);
      }
    }
    for (int z = HZ0 + 3; z < HZ1; z += 6) {
      if (Math.abs(z - z(13)) > 3) {
        Buttresses.buttress(t, HX0, z, -1, 0, 0, 1, DECK + 1, ROOF - 2);
        Buttresses.buttress(t, HX1, z, 1, 0, 0, 1, DECK + 1, ROOF - 2);
      }
      if (Math.abs(z + 3 - z(13)) > 2) {
        for (final int fx : new int[] {HX0, HX1}) {
          slit(t, fx, z + 3);
        }
      }
    }
  }

  private static void slit(final Template t, final int x, final int z) {
    t.set(x, DECK + 9, z, "shroomlight");
    t.fill(x, DECK + 6, z, x, DECK + 8, z, "iron_bars");
  }

  private static void gates(final Template t) {
    for (final int x : new int[] {HX0, HX1}) {
      t.air(x, DECK + 1, z(12), x, DECK + 4, z(14));
      t.fill(x, DECK + 5, z(11), x, DECK + 5, z(15), "gilded_blackstone");
    }
    t.fill(0, DECK, z(11), HX0, DECK, z(15), "polished_blackstone");
    t.fill(HX1, DECK, z(11), W - 1, DECK, z(15), "polished_blackstone");
    for (final int x : new int[] {0, 2, 4, W - 1, W - 3, W - 5}) {
      Ramparts.rail(t, x, DECK + 1, z(11));
      Ramparts.rail(t, x, DECK + 1, z(15));
    }
  }
}
