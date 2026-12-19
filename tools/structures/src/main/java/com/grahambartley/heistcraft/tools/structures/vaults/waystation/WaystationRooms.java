package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import com.grahambartley.heistcraft.tools.structures.world.Jacket;
import java.util.List;

final class WaystationRooms {

  static final List<String> ROOMS = List.of("store_room", "guard_room", "assay_office");
  static final String JACKET = "stone_bricks";
  static final String WALL = "stone_bricks";
  static final int W = VaultRoom.W;
  static final int H = VaultRoom.H;
  static final int D = VaultRoom.D;
  static final int STAND = 2;
  static final int DOOR_Z = 5;

  private WaystationRooms() {}

  static Template build(final String path, final String room) {
    final Template t =
        switch (room) {
          case "store_room" -> storeRoom(path);
          case "guard_room" -> guardRoom(path);
          case "assay_office" -> assayOffice(path);
          default -> throw new IllegalArgumentException("No waystation room " + room);
        };
    final Template jacketed = Jacket.wrap(t, JACKET);
    Jacket.openWay(jacketed, new Pos(0, STAND, DOOR_Z), "east", 2, 3);
    return jacketed;
  }

  static Template jacketedVault(final String path, final String variant) {
    return Jacket.wrap(VaultRoom.build(path, variant), JACKET);
  }

  private static Template shell(final String path, final String floor) {
    final Template t = new Template(path, W, H, D);
    t.fill(0, 0, 0, W - 1, H - 1, D - 1, WALL);
    t.air(1, STAND - 1, 1, W - 2, H - 2, D - 2);
    t.fill(1, STAND - 1, 1, W - 2, STAND - 1, D - 2, floor);
    t.air(0, STAND, DOOR_Z, 0, STAND + 2, DOOR_Z + 1);
    t.jigsaw(
        0,
        STAND - 1,
        DOOR_Z,
        "west",
        "waystation_room",
        "waystation_room_door",
        Template.EMPTY_POOL,
        of(floor),
        "aligned",
        "north",
        0);
    return t;
  }

  private static Template storeRoom(final String path) {
    final Template t = shell(path, "smooth_stone");
    t.fill(1, STAND - 1, DOOR_Z, 13, STAND - 1, DOOR_Z + 1, "polished_andesite");
    for (int x = 3; x <= 7; x++) {
      Furnishing.crate(t, x, STAND, 1, "barrel", x % 2 == 0 ? "barrel" : null);
      Furnishing.crate(t, x, STAND, 10, x % 2 == 1 ? "barrel" : "spruce_planks", null);
    }
    t.fill(13, STAND - 1, 2, 13, STAND - 1, 9, "chiseled_stone_bricks");
    t.fill(12, STAND, 2, 12, STAND + 2, 2, "iron_bars");
    t.fill(12, STAND, 9, 12, STAND + 2, 9, "iron_bars");
    VaultFixtures.box(t, 13, STAND, 3, "west", "ordinary");
    VaultFixtures.box(t, 13, STAND, 5, "west", "ordinary");
    VaultFixtures.box(t, 13, STAND, 7, "west", "ordinary");
    tripwire(t, 9);
    VaultFixtures.marker(t, 5, STAND, 8, "turnkey_post");
    VaultFixtures.marker(t, 11, STAND, 5, "turnkey_post");
    VaultFixtures.route(t, 4, STAND, 3, 0, 0);
    VaultFixtures.route(t, 11, STAND, 3, 0, 0);
    VaultFixtures.route(t, 4, STAND, 8, 0, 1);
    VaultFixtures.route(t, 11, STAND, 8, 0, 1);
    Furnishing.hangingLantern(t, 3, H - 2, 5, false, 0);
    Furnishing.hangingLantern(t, 11, H - 2, 6, false, 0);
    VaultFixtures.lamp(t, 7, H - 2, 5);
    return t;
  }

  private static Template guardRoom(final String path) {
    final Template t = shell(path, "spruce_planks");
    for (final int x : new int[] {5, 7, 9}) {
      t.set(x, STAND, 2, of("red_bed", "facing", "north", "part", "foot", "occupied", "false"));
      t.set(x, STAND, 1, of("red_bed", "facing", "north", "part", "head", "occupied", "false"));
    }
    VaultFixtures.box(t, 11, STAND, 1, "south", "locker");
    VaultFixtures.box(t, 12, STAND, 1, "south", "locker");
    t.fill(7, STAND, 6, 9, STAND, 7, of("spruce_slab", "type", "top"));
    t.set(8, STAND + 1, 6, of("candle", "candles", 2, "lit", "false"));
    t.set(6, STAND, 6, of("spruce_slab", "type", "bottom"));
    t.set(10, STAND, 7, of("spruce_slab", "type", "bottom"));
    VaultFixtures.box(t, 13, STAND, 4, "west", "ordinary");
    VaultFixtures.box(t, 13, STAND, 7, "west", "ordinary");
    Furnishing.decor(t, 13, STAND + 2, 5, "key_rack", "west");
    final Pos bell = new Pos(12, H - 2, 10);
    VaultFixtures.bell(t, bell.x(), bell.y(), bell.z(), "east", "ceiling");
    VaultFixtures.bellPull(t, bell, 12, STAND + 1, 10, "north", H - 2);
    VaultFixtures.marker(t, 4, STAND, 8, "turnkey_post");
    VaultFixtures.marker(t, 11, STAND, 5, "turnkey_post");
    VaultFixtures.marker(t, 8, STAND, 9, "bellringer_post");
    VaultFixtures.route(t, 3, STAND, 3, 0, 0);
    VaultFixtures.route(t, 12, STAND, 3, 0, 0);
    VaultFixtures.route(t, 3, STAND, 9, 0, 1);
    VaultFixtures.route(t, 10, STAND, 9, 0, 1);
    Furnishing.hangingLantern(t, 4, H - 2, 5, false, 0);
    Furnishing.hangingLantern(t, 11, H - 2, 8, false, 0);
    VaultFixtures.lamp(t, 8, H - 2, 4);
    return t;
  }

  private static Template assayOffice(final String path) {
    final Template t = shell(path, "dark_oak_planks");
    t.set(5, STAND, 1, of("blast_furnace", "facing", "south", "lit", "false"));
    t.set(6, STAND, 1, of("furnace", "facing", "south", "lit", "false"));
    t.set(7, STAND, 1, "smithing_table");
    t.set(8, STAND, 1, "cauldron");
    t.set(9, STAND, 1, of("anvil", "facing", "east"));
    t.set(10, STAND, 1, "barrel");
    Furnishing.decor(t, 10, STAND + 1, 1, "coin_tray", "south");
    t.fill(9, STAND, 7, 11, STAND, 7, of("dark_oak_slab", "type", "top"));
    Furnishing.decor(t, 9, STAND + 1, 7, "ledger_stack", "south");
    Furnishing.decor(t, 11, STAND + 1, 7, "coin_tray", "south");
    t.set(10, STAND + 1, 7, of("candle", "candles", 3, "lit", "false"));
    VaultFixtures.box(t, 13, STAND, 3, "west", "ordinary");
    VaultFixtures.box(t, 13, STAND, 9, "west", "ordinary");
    tripwire(t, 3);
    VaultFixtures.marker(t, 10, STAND, 8, "clerk_post");
    VaultFixtures.marker(t, 6, STAND, 9, "turnkey_post");
    VaultFixtures.route(t, 5, STAND, 4, 0, 0);
    VaultFixtures.route(t, 11, STAND, 4, 0, 0);
    VaultFixtures.route(t, 5, STAND, 9, 0, 1);
    VaultFixtures.route(t, 12, STAND, 9, 0, 1);
    Furnishing.hangingLantern(t, 7, H - 2, 4, false, 0);
    Furnishing.hangingLantern(t, 10, H - 2, 9, false, 0);
    VaultFixtures.lamp(t, 7, H - 2, 7);
    return t;
  }

  private static void tripwire(final Template t, final int x) {
    t.set(x, STAND, 1, hook("south"));
    t.set(x, STAND, D - 2, hook("north"));
    for (int z = 2; z <= D - 3; z++) {
      t.set(
          x,
          STAND,
          z,
          of(
              "tripwire",
              "attached",
              "true",
              "disarmed",
              "false",
              "east",
              "false",
              "north",
              "true",
              "powered",
              "false",
              "south",
              "true",
              "west",
              "false"));
    }
  }

  private static String hook(final String facing) {
    return of("tripwire_hook", "attached", "true", "facing", facing, "powered", "false");
  }
}
