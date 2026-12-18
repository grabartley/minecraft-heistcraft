package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class CrewRoom {

  private CrewRoom() {}

  static void walls(final Template t, final int h) {
    final String wall = FoundryHall.WALL;
    t.fill(1, 2, 19, 6, 10, 19, wall);
    t.fill(7, 2, 19, 7, 10, 23, wall);
    t.fill(1, 10, 19, 7, h - 3, 23, wall);
    t.air(4, 2, 19, 5, 4, 19);
    for (final int x : new int[] {4, 5}) {
      for (final int y : new int[] {2, 3, 4}) {
        VaultFixtures.shutter(t, x, y, 19, "north");
      }
    }
  }

  static void furnish(final Template t, final String variant) {
    t.fill(1, 6, 20, 6, 9, 23, "deepslate_bricks");
    t.fill(1, 2, 20, 1, 3, 23, "barrel");
    VaultFixtures.box(t, 1, 2, 18, "north", "locker");
    VaultFixtures.box(t, 2, 2, 18, "north", "locker");
    t.fill(2, 2, 22, 3, 2, 22, of("spruce_slab", "type", "top"));
    t.set(2, 3, 22, of("cake", "bites", variant.equals("a") ? "2" : "4"));
    t.set(3, 3, 22, "decorated_pot");
    t.set(2, 2, 21, of("spruce_stairs", "facing", "north", "half", "bottom"));
    t.set(4, 2, 23, of("spruce_stairs", "facing", "east", "half", "bottom"));
    t.set(3, 5, 21, of("lantern", "hanging", "true"));
  }
}
