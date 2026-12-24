package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.treasury.TreasuryLayout.SHELL;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class VaultRoom {

  static final int W = 33;
  static final int H = 22;
  static final int D = 33;

  private VaultRoom() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/black_treasury/vault_room_" + variant, W, H, D);
    floors(t);
    dropFloor(t);
    VaultFixtures.seed(t, 17, 9, 0, "south", "netherite", 3, 4);
    for (int x = 15; x < 18; x++) {
      for (int y = 9; y < 13; y++) {
        if (x != 17 || y != 9) {
          t.set(x, y, 0, AIR);
        }
      }
    }
    ceiling(t);
    dais(t);
    ThroneOfLedgers.build(t);
    boxes(t);
    Furnishing.lockers(t, 2, 10, D - 2, W - 3, 13, D - 2, "north");
    t.air(15, 10, D - 2, 15, 11, D - 2);
    t.air(17, 10, D - 2, 17, 11, D - 2);
    t.set(16, 11, D - 2, AIR);
    BossHall.walls(t, W, H);
    VaultFixtures.crewBox(t, 2, 9, 16, "east");
    BossHall.auditBenches(t);
    for (final int[] c : new int[][] {{4, 4}, {28, 4}, {4, 28}, {28, 28}}) {
      ChainRig.heavyChain(t, c[0], c[1], 9, H - 3);
      VaultFixtures.marker(t, c[0], 10, c[1], "chain");
    }
    jigsaws(t);
    return t;
  }

  private static void floors(final Template t) {
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, SHELL);
    t.air(1, 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 3, D - 2, "lava");
    t.fill(1, 8, 1, W - 2, 8, D - 2, "polished_blackstone");
    t.fill(1, 1, 1, W - 2, 8, 4, "polished_blackstone_bricks");
    t.fill(1, 1, 28, W - 2, 8, D - 2, "polished_blackstone_bricks");
    t.fill(1, 8, 1, W - 2, 8, 4, "polished_blackstone");
    t.fill(1, 8, 28, W - 2, 8, D - 2, "chiseled_polished_blackstone");
    for (int z = 5; z < 28; z++) {
      for (final int x : new int[] {1, 2, 3, 29, 30, 31}) {
        t.set(x, 8, z, (x + z) % 7 == 0 ? "gilded_blackstone" : "polished_blackstone");
      }
    }
  }

  private static void dropFloor(final Template t) {
    for (int i = 0, cx = 5; cx < 28; i++, cx += 3) {
      for (int j = 0, cz = 6; cz < 27; j++, cz += 3) {
        final String b = (i + j) % 2 != 0 ? "polished_blackstone" : "blackstone";
        t.fill(cx - 1, 8, cz - 1, cx + 1, 8, cz + 1, b);
        VaultFixtures.marker(t, cx, 9, cz, "drop_floor");
      }
    }
  }

  private static void ceiling(final Template t) {
    for (int x = 4; x < W - 2; x += 4) {
      t.fill(x, H - 2, 1, x, H - 2, D - 2, "polished_blackstone_bricks");
    }
    for (final int[] c : new int[][] {{10, 16}, {22, 16}, {16, 10}, {16, 22}}) {
      t.fill(c[0], H - 6, c[1], c[0], H - 2, c[1], of("chain", "axis", "y"));
      t.set(c[0], H - 7, c[1], TreasuryLayout.HANGING_LANTERN);
    }
    VaultFixtures.highLamp(t, 16, H - 2, 16);
    VaultFixtures.highLamp(t, 8, H - 2, 30);
    VaultFixtures.highLamp(t, 24, H - 2, 30);
  }

  private static void dais(final Template t) {
    t.fill(9, 9, 28, 23, 9, 31, of("polished_blackstone_slab", "type", "bottom"));
    t.fill(13, 9, 29, 19, 9, 31, "polished_blackstone");
    t.set(10, 9, 30, "polished_blackstone");
  }

  private static void boxes(final Template t) {
    VaultFixtures.box(t, 8, 9, 29, "north");
    VaultFixtures.box(t, 24, 9, 29, "north");
    VaultFixtures.box(t, 6, 9, 28, "east");
    VaultFixtures.box(t, 26, 9, 28, "west");
    VaultFixtures.box(t, 10, 10, 30, "north", "bonus");
    VaultFixtures.box(t, 16, 10, 31, "north", "top");
    VaultFixtures.marker(t, 16, 9, 16, "boss_post");
  }

  private static void jigsaws(final Template t) {
    final String pool = TreasuryLayout.POOL;
    t.jigsaw(
        16,
        8,
        0,
        "north",
        "treasury_room",
        "treasury_door",
        "minecraft:empty",
        SHELL,
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        11,
        16,
        "east",
        "treasury_room_side",
        "treasury_skin",
        pool + "skin_side",
        SHELL,
        "aligned",
        "north",
        0);
    t.jigsaw(
        0,
        11,
        16,
        "west",
        "treasury_room_side",
        "treasury_skin",
        pool + "skin_side",
        SHELL,
        "aligned",
        "north",
        0);
    t.jigsaw(
        16,
        11,
        D - 1,
        "south",
        "treasury_room_side",
        "treasury_skin_end",
        pool + "skin_end",
        SHELL,
        "aligned",
        "north",
        0);
    t.jigsaw(
        16,
        0,
        16,
        "down",
        "treasury_room_bottom",
        "treasury_keel",
        pool + "vault_keel",
        SHELL,
        "aligned",
        "north",
        0);
    t.jigsaw(
        16,
        H - 1,
        16,
        "up",
        "treasury_room_top",
        "treasury_roof",
        pool + "vault_roof",
        SHELL,
        "aligned",
        "north",
        0);
  }
}
