package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.MC;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class BackOfHouse {

  private BackOfHouse() {}

  static void build(final Template t, final BankPalette p, final String variant) {
    final String planks = p.staff() + "_planks";
    final String log = of("stripped_" + p.staff() + "_log", "axis", "z");
    for (int x = 5; x < 30; x++) {
      for (int z = 5; z < 14; z++) {
        final String cell = t.get(x, 2, z);
        if ((MC + p.smooth()).equals(cell) || (MC + p.floor2()).equals(cell)) {
          t.set(x, 2, z, planks);
        }
      }
    }
    staffDeck(t, 8, planks, log);
    staffDeck(t, 13, planks, null);
    t.fill(13, 9, 5, 13, 12, 13, planks);
    t.air(13, 9, 12, 13, 10, 12);
    t.fill(20, 9, 5, 20, 12, 13, planks);
    t.air(20, 9, 6, 20, 10, 6);
    t.fill(27, 9, 5, 27, 12, 13, planks);
    t.air(27, 9, 5, 27, 10, 5);
    t.fill(28, 9, 11, 29, 12, 13, planks);
    kitchen(t, p, variant);
    stairToOffices(t, p);
    Offices.countingRoom(t, p, variant);
    Offices.managersOffice(t, p, variant);
    Offices.recordsRoom(t);
    for (final int[] lantern : new int[][] {{14, 11}, {22, 11}, {17, 10}}) {
      t.set(lantern[0], 7, lantern[1], of("lantern", "hanging", "true"));
    }
  }

  static void staffDeck(final Template t, final int y, final String block, final String beam) {
    for (int x = 5; x < 30; x++) {
      for (int z = 5; z < 14; z++) {
        if (!BankShafts.inShaft(x, z)) {
          t.set(x, y, z, beam != null && x % 4 == 1 ? beam : block);
        }
      }
    }
  }

  static void table(
      final Template t,
      final int x0,
      final int y,
      final int z0,
      final int x1,
      final int z1,
      final String wood) {
    t.fill(x0, y, z0, x1, y, z1, of(wood + "_slab", "type", "top"));
  }

  private static void kitchen(final Template t, final BankPalette p, final String variant) {
    final String wood = p.staff();
    final boolean a = variant.equals("a");
    t.fill(5, 3, 11, 7, 7, 11, wood + "_planks");
    Doors.door(t, 6, 3, 11, wood + "_door", "north");
    t.set(5, 3, 5, of("smoker", "facing", "south", "lit", "false"));
    t.set(6, 3, 5, "barrel");
    t.set(7, 3, 5, a ? "cauldron" : of("smoker", "facing", "south", "lit", "false"));
    t.fill(8, 3, 5, 8, 7, 5, wood + "_planks");
    for (int x = 9; x < 12; x++) {
      t.set(x, 3, 5, x % 2 != 0 ? "barrel" : "composter");
    }
    t.set(9, 4, 5, "barrel");
    table(t, 5, 3, 8, 5, 9, wood);
    t.set(5, 4, 8, of("cake", "bites", a ? "3" : "5"));
    t.set(5, 4, 9, "decorated_pot");
    t.set(6, 3, 8, of(wood + "_stairs", "facing", "east", "half", "bottom"));
    t.set(6, 3, 9, of(wood + "_stairs", "facing", "east", "half", "bottom"));
    t.set(6, 7, 7, of("lantern", "hanging", "true"));
    VaultFixtures.box(t, 5, 3, 7, "east", "locker");
    VaultFixtures.box(t, 5, 3, 10, "east", "locker");
  }

  private static void stairToOffices(final Template t, final BankPalette p) {
    final String wood = p.staff();
    t.fill(27, 3, 5, 27, 7, 10, wood + "_planks");
    t.air(28, 3, 5, 29, 7, 13);
    t.set(28, 7, 13, of("lantern", "hanging", "true"));
    for (int k = 0; k < 6; k++) {
      if (k != 0) {
        t.fill(28, 3, 11 - k, 29, 2 + k, 11 - k, wood + "_planks");
      }
      t.fill(
          28,
          3 + k,
          11 - k,
          29,
          3 + k,
          11 - k,
          of(wood + "_stairs", "facing", "north", "half", "bottom", "shape", "straight"));
    }
    t.fill(28, 3, 5, 29, 7, 5, wood + "_planks");
    t.air(28, 8, 7, 29, 12, 10);
    t.air(28, 9, 6, 29, 12, 6);
  }
}
