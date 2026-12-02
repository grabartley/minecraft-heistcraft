package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;

final class ReserveGallery {

  static final int W = 47;
  static final int H = 12;
  static final int D = 15;
  static final int[][] SENSORS_A = {
    {12, 4}, {12, 10}, {19, 7}, {24, 3}, {24, 11}, {30, 7}, {36, 4}, {36, 10}, {41, 7}
  };
  static final int[][] SENSORS_B = {
    {11, 7}, {17, 3}, {17, 11}, {23, 7}, {29, 3}, {29, 11}, {35, 7}, {41, 4}, {41, 10}
  };
  private static final String SIDE_ROOM_POOL = NAMESPACE + "vault/deep_reserve/side_room";
  private static final String POLISHED = "minecraft:polished_deepslate";

  private ReserveGallery() {}

  static Template build(final String variant) {
    final boolean a = variant.equals("a");
    final Template t = new Template("vault/deep_reserve/gallery_" + variant, W, H, D);
    hall(t, a);
    sculk(t, a);
    furnish(t);
    sideDoors(t, a ? 12 : 20, a ? 30 : 36);
    fixtures(t);
    return t;
  }

  private static void hall(final Template t, final boolean a) {
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, "deepslate_bricks");
    t.air(1, 2, 1, W - 2, H - 2, D - 2);
    t.fill(1, 1, 1, W - 2, 1, D - 2, "deepslate_tiles");
    for (int x = 3; x < W - 1; x += 6) {
      for (final int z : new int[] {1, D - 2}) {
        t.fill(x, 2, z, x, H - 3, z, "polished_deepslate");
      }
      t.fill(x, H - 2, 1, x, H - 2, D - 2, "polished_deepslate");
      t.set(x, H - 3, 2, "polished_deepslate");
      t.set(x, H - 3, D - 3, "polished_deepslate");
    }
    for (final int x : a ? new int[] {9, 27} : new int[] {15, 33}) {
      for (final int z : new int[] {1, D - 2}) {
        t.fill(x, 2, z, x + 3, 5, z, "bookshelf");
        t.fill(x, 6, z, x + 3, 7, z, "cobbled_deepslate");
      }
    }
  }

  private static void sculk(final Template t, final boolean a) {
    for (int x = 8; x < W - 3; x++) {
      for (int z = 1; z < D - 1; z++) {
        if ((x * 7 + z * 13) % 11 < (x - 4) / 7.0) {
          t.set(x, 1, z, "sculk");
        }
      }
    }
    t.fill(16, 1, 6, 30, 1, 8, "sculk");
    for (final int[] sensor : a ? SENSORS_A : SENSORS_B) {
      t.set(
          sensor[0],
          2,
          sensor[1],
          of("sculk_sensor", "power", 0, "sculk_sensor_phase", "inactive", "waterlogged", "false"));
    }
    for (final int[] shrieker : new int[][] {{22, 2}, {22, 12}, {38, 2}, {38, 12}}) {
      t.set(
          shrieker[0],
          2,
          shrieker[1],
          of(
              "sculk_shrieker",
              "can_summon",
              "false",
              "shrieking",
              "false",
              "waterlogged",
              "false"));
      t.set(shrieker[0], 1, shrieker[1], "sculk");
    }
    for (final int[] catalyst : new int[][] {{16, 2}, {32, 12}}) {
      t.set(catalyst[0], 1, catalyst[1], "sculk_catalyst");
    }
  }

  private static void furnish(final Template t) {
    t.set(6, 2, 12, of("barrel", "facing", "up", "open", "true"));
    t.set(7, 2, 12, of("lantern", "hanging", "false"));
    t.set(6, 2, 2, of("lantern", "hanging", "false"));
    Books.notice(t, 3, 4, 2, "south", "dark_oak", "reserve", "stacks", 3);
    for (int x = 10; x < W - 3; x += 3) {
      final int z = 2 + x % 2 * 11;
      if (AIR.equals(t.get(x, 2, z))) {
        t.set(x, 2, z, of("sculk_vein", "down", "true", "waterlogged", "false"));
      }
    }
    VaultFixtures.highLamp(t, 8, H - 3, 7);
    t.set(8, H - 2, 7, "polished_deepslate");
    VaultFixtures.highLamp(t, 38, H - 3, 7);
    t.set(38, H - 2, 7, "polished_deepslate");
  }

  private static void sideDoors(final Template t, final int north, final int south) {
    t.fill(north - 1, 1, 0, north + 1, 4, 0, "polished_deepslate");
    t.fill(south - 1, 1, D - 1, south + 1, 4, D - 1, "polished_deepslate");
    VaultFixtures.sideDoor(t, north, 2, 0, "north");
    t.set(north, 3, 0, AIR);
    VaultFixtures.sideDoor(t, south, 2, D - 1, "south");
    t.set(south, 3, D - 1, AIR);
    t.jigsaw(
        north,
        1,
        0,
        "north",
        "reserve_side",
        "reserve_side_room",
        SIDE_ROOM_POOL,
        POLISHED,
        "aligned",
        "north",
        0);
    t.jigsaw(
        south,
        1,
        D - 1,
        "south",
        "reserve_side",
        "reserve_side_room",
        SIDE_ROOM_POOL,
        POLISHED,
        "aligned",
        "north",
        0);
  }

  private static void fixtures(final Template t) {
    VaultFixtures.marker(t, 5, 2, 7, "entrance");
    VaultFixtures.box(t, 1, 2, 7, "east", "rescue");
    VaultFixtures.marker(t, 10, 2, 7, "warden_post");
    VaultFixtures.marker(t, 14, 2, 7, "way_out");
    t.air(W - 1, 2, 6, W - 1, 5, 8);
    t.air(3, H - 2, 3, 5, H - 1, 5);
    for (int y = 2; y < H; y++) {
      t.set(4, y, 6, of("ladder", "facing", "north"));
    }
    for (int y = 2; y < H - 1; y++) {
      t.set(4, y, 7, "polished_deepslate");
    }
    t.jigsaw(
        4,
        H - 1,
        4,
        "up",
        "reserve_shaft_top",
        "reserve_shaft_join",
        "minecraft:empty",
        "minecraft:air",
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        1,
        6,
        "east",
        "reserve_door",
        "reserve_room",
        NAMESPACE + "vault/deep_reserve/vault_room",
        "minecraft:deepslate_tiles",
        "aligned",
        "north",
        0);
  }
}
