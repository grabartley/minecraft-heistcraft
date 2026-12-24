package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class MintVaultRoom {

  static final String SHELL = NAMESPACE + "reinforced_iron";
  static final int W = 25;
  static final int H = 11;
  static final int D = 19;

  private MintVaultRoom() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/mint/vault_room_" + variant, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL);
    t.air(1, 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 1, D - 2, "polished_blackstone_bricks");
    t.fill(1, 1, 8, W - 2, 1, 10, "polished_deepslate");
    VaultFixtures.seed(t, 0, 2, 8, "east", "iron", 2, 3);
    t.air(0, 3, 8, 0, 4, 9);
    t.air(0, 2, 9, 0, 2, 9);
    ribs(t);
    for (final int[] source :
        new int[][] {{21, 5}, {21, 13}, {16, 5}, {16, 13}, {11, 5}, {11, 13}, {22, 9}}) {
      t.set(source[0], H - 2, source[1], of("iron_bars"));
      VaultFixtures.marker(t, source[0], H - 3, source[1], "fluid_source");
    }
    benches(t);
    boxes(t);
    lights(t);
    Furnishing.lockers(t, 2, 3, 1, W - 3, 6, 1, "south");
    Furnishing.lockers(t, 2, 3, D - 2, W - 3, 6, D - 2, "north");
    Furnishing.lockers(t, W - 2, 3, 2, W - 2, 6, D - 3, "west");
    t.set(23, 3, 9, AIR);
    counters(t);
    t.jigsaw(
        0,
        1,
        8,
        "west",
        "mint_room",
        "mint_room_door",
        "minecraft:empty",
        SHELL,
        "aligned",
        "north",
        0);
    t.jigsaw(
        12,
        H - 1,
        9,
        "up",
        "mint_room_top",
        "mint_reservoir_floor",
        NAMESPACE + "vault/mint/reservoir",
        SHELL,
        "aligned",
        "north",
        0);
    return t;
  }

  private static void ribs(final Template t) {
    for (int x = 3; x < W - 1; x += 4) {
      t.fill(x, H - 2, 1, x, H - 2, D - 2, "polished_blackstone_bricks");
      for (final int z : new int[] {1, D - 2}) {
        t.fill(x, 2, z, x, H - 3, z, "polished_blackstone_bricks");
      }
    }
  }

  private static void benches(final Template t) {
    for (final int[] bench : new int[][] {{6, 4}, {6, 14}, {11, 4}, {11, 14}}) {
      final int x = bench[0];
      final int z = bench[1];
      t.fill(x, 2, z, x + 1, 2, z + 1, "polished_blackstone_bricks");
      t.set(x, 3, z, of("anvil", "facing", "north"));
      t.set(x + 1, 3, z + 1, "stonecutter");
      t.fill(x, 4, z, x, H - 3, z, of("chain", "axis", "y"));
    }
  }

  private static void boxes(final Template t) {
    VaultFixtures.box(t, 9, 2, 2, "south");
    VaultFixtures.box(t, 9, 2, D - 3, "north");
    VaultFixtures.box(t, 14, 2, 2, "south");
    VaultFixtures.box(t, 14, 2, D - 3, "north");
    VaultFixtures.box(t, 19, 2, 2, "south", "bonus");
    VaultFixtures.box(t, 19, 2, D - 3, "north");
    t.fill(21, 2, 6, 21, 4, 8, "iron_bars");
    t.fill(21, 2, 10, 21, 4, 12, "iron_bars");
    t.fill(22, 1, 7, 23, 1, 11, "chiseled_polished_blackstone");
    VaultFixtures.box(t, 23, 2, 9, "west", "top");
    VaultFixtures.crewBox(t, 23, 2, 13, "west");
  }

  private static void lights(final Template t) {
    for (final int x : new int[] {4, 12, 18}) {
      t.set(x, H - 3, 9, of("lantern", "hanging", "true"));
      t.set(x, H - 2, 9, of("chain", "axis", "y"));
    }
    VaultFixtures.highLamp(t, 8, H - 2, 9);
  }

  private static void counters(final Template t) {
    for (final int z : new int[] {3, D - 4}) {
      final String facing = z == 3 ? "north" : "south";
      for (int x = 5; x < 20; x += 7) {
        if (AIR.equals(t.get(x, 2, z))) {
          t.fill(x, 2, z, x + 1, 2, z, of("polished_blackstone_slab", "type", "top"));
          Furnishing.decor(t, x, 3, z, "coin_tray", facing);
          Furnishing.decor(t, x + 1, 3, z, "ledger_stack", facing);
        }
      }
    }
  }
}
