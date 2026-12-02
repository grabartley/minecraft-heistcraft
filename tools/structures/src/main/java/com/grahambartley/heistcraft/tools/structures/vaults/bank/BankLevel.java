package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.LX;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.LZ;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.OX;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.OZ;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.RING;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.SX;
import static com.grahambartley.heistcraft.tools.structures.vaults.bank.BankShafts.SZ;

import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class BankLevel {

  static final int W = 23;
  static final int H = 12;
  static final int D = 11;

  record Spec(String metal, int k, int doorWidth, int doorHeight, String nextPool) {}

  private BankLevel() {}

  static Template build(final Spec spec, final String variant) {
    final String metal = spec.metal();
    final boolean diamond = metal.equals("diamond");
    final Template t = new Template("vault/bank/level_" + metal + "_" + variant, W, H, D);
    final String wall = diamond ? "polished_deepslate" : "smooth_quartz";
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "stone_bricks");
    t.fill(0, 2, 0, W - 1, H - 1, D - 1, wall);
    t.air(1, 3, 1, W - 2, 8, D - 2);
    t.fill(1, 2, 1, W - 2, 2, D - 2, diamond ? "deepslate_tiles" : "polished_andesite");
    t.fill(1, 2, 9, W - 2, 2, 9, "smooth_stone");
    final int ox = OX - LX;
    final int oz = OZ - LZ;
    final int wx = SX - LX;
    final int wz = SZ - LZ;
    BankShafts.shaftWell(t, wx, wz, 0, H - 1);
    t.air(wx + 4, 3, wz + 1, wx + 4, 5, wz + 2);
    BankShafts.cageRow(t, wx + 4, 3, wz + 1, wz + 2);
    t.fill(wx + 3, 2, wz + 1, wx + 3, 2, wz + 2, "smooth_stone_slab");
    if (diamond) {
      t.fill(wx + 1, 0, wz + 1, wx + 3, 1, wz + 3, "stone_bricks");
      t.fill(wx + 1, 2, wz + 1, wx + 3, 2, wz + 3, "smooth_stone");
    }
    t.air(ox, 0, oz, ox + 6, H - 1, oz + 6);
    t.fill(ox + 2, 0, oz + 2, ox + 4, H - 1, oz + 4, wall);
    final int k = spec.k();
    Stairs.spiral(
        t, ox, oz, 2 - RING * (k - 1), 4, "stone_brick_stairs", "polished_andesite", RING * k);
    if (!diamond) {
      Stairs.spiral(
          t, ox, oz, 2 - RING * k, 1, "stone_brick_stairs", "polished_andesite", RING * k);
    }
    for (final int x : new int[] {9, 12}) {
      t.set(x, 8, 5, of("lantern", "hanging", "true"));
    }
    VaultFixtures.highLamp(t, 10, 8, 8);
    t.fill(7, 3, 1, 8, 3, 1, "polished_andesite");
    for (final int x : new int[] {7, 13}) {
      t.fill(x, 3, 1, x, 7, 1, "quartz_pillar");
    }
    VaultFixtures.marker(t, ox - 3, 3, oz + 1, "way_out");
    doorway(t, metal, spec.doorWidth(), spec.doorHeight());
    t.jigsaw(
        4,
        H - 1,
        4,
        "up",
        "bank_level_top",
        "bank_hall",
        "minecraft:empty",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
    if (spec.nextPool() != null) {
      t.jigsaw(
          4,
          0,
          4,
          "down",
          "bank_hall",
          "bank_level_top",
          NAMESPACE + spec.nextPool(),
          "minecraft:smooth_stone",
          "aligned",
          "north",
          0);
    }
    if (k == 1) {
      coalDoor(t);
    }
    return t;
  }

  private static void doorway(final Template t, final String metal, final int w, final int h) {
    final int from = 10 - (w - 1) / 2 + (w % 2 == 0 ? 1 : 0) - 1;
    t.air(from, 3, D - 1, 10 + w / 2, 2 + h, D - 1);
    t.jigsaw(
        10,
        2,
        D - 1,
        "south",
        "bank_" + metal + "_door",
        "bank_" + metal + "_room",
        NAMESPACE + "vault/bank/vault_room_" + metal,
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
  }

  private static void coalDoor(final Template t) {
    t.air(W - 1, 3, 9, W - 1, 5, 9);
    for (final int y : new int[] {3, 4, 5}) {
      VaultFixtures.shutter(t, W - 1, y, 9, "east");
    }
    t.jigsaw(
        W - 1,
        2,
        9,
        "east",
        "bank_coal_door",
        "bank_coal",
        NAMESPACE + "vault/bank/coal_cellar",
        "minecraft:smooth_stone",
        "aligned",
        "north",
        0);
  }
}
