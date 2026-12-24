package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Doors;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.Roofs;
import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;

final class Cabin {

  static final int W = 25;
  static final int H = 14;
  static final int D = 22;
  static final int X0 = 6;
  static final int X1 = 20;
  static final int Z0 = 8;
  static final int Z1 = 17;
  static final String OVERHANG = "the ridge end of the roof overhangs like an eave";
  static final String ROOF_VOID = "a void in the roof between two beams, never meant to be entered";

  private Cabin() {}

  static String path(final String biome, final String variant) {
    return "vault/waystation/" + biome + "/cabin_" + variant;
  }

  static Template build(final String biome, final String variant) {
    final WaystationPalette p = WaystationPalette.BIOMES.get(biome);
    final Template t = new Template(path(biome, variant), W, H, D);
    CabinYard.build(t, p, W);
    hall(t, p, variant);
    porch(t, p);
    windows(t, p, variant);
    chimney(t, p);
    CabinRooms.clerksCorner(t, p);
    CabinRooms.guardsTable(t, p, variant);
    t.fill(X0 + 1, 2, Z0 + 1, X0 + 3, 2, Z0 + 1, "barrel");
    t.set(X0 + 1, 3, Z0 + 1, "barrel");
    Furnishing.coatStand(t, 11, 2, 9);
    t.set(13, 5, 11, of("lantern", "hanging", "true"));
    t.set(13, 6, 11, of(p.planks()));
    cellarStair(t, p);
    CabinRooms.cellarHatch(t);
    barracks(t, p, variant);
    CabinRooms.guardBunks(t);
    markers(t);
    if (variant.equals("b")) {
      for (final int z : new int[] {7, 18}) {
        t.exempt(13, 13, z, "OVERHANG", OVERHANG);
      }
      t.exempt(12, 7, 9, "ROOM", ROOF_VOID);
    }
    jigsaws(t, p);
    t.clearFrom(3);
    return t;
  }

  private static void hall(final Template t, final WaystationPalette p, final String variant) {
    t.fill(X0, 0, Z0, X1, 0, Z1, of(p.base()));
    t.fill(X0 + 1, 1, Z0 + 1, X1 - 1, 1, Z1 - 1, of(p.planks()));
    t.fill(X0, 1, Z0, X1, 1, Z0, of(p.base()));
    t.fill(X0, 1, Z1, X1, 1, Z1, of(p.base()));
    t.fill(X0, 1, Z0, X0, 1, Z1, of(p.base()));
    t.fill(X1, 1, Z0, X1, 1, Z1, of(p.base()));
    CabinFrame.walls(t, p, X0, X1, Z0, Z1, 2, 5);
    t.fill(X0 + 1, 2, Z0 + 1, X1 - 1, 5, Z1 - 1, AIR);
    if (variant.equals("a")) {
      Roofs.gableX(t, X0, X1, Z0, Z1, 6, p.roof(), p.roofSlab(), of(p.planks()), null, 1);
    } else {
      Roofs.gableZ(t, X0, X1, Z0, Z1, 6, p.roof(), p.roofSlab(), of(p.planks()), null, 1);
    }
    for (int x = X0 + 2; x < X1 - 1; x += 4) {
      t.fill(x, 6, Z0 + 1, x, 6, Z1 - 1, of(p.log(), "axis", "z"));
    }
    Doors.door(t, 12, 2, Z0, p.door(), "south", "right");
    Doors.door(t, 13, 2, Z0, p.door(), "south", "left");
  }

  private static void porch(final Template t, final WaystationPalette p) {
    t.fill(9, 0, 5, 16, 0, 7, of(p.base()));
    t.fill(9, 1, 6, 16, 1, 7, of(p.planks()));
    t.fill(12, 1, 5, 13, 1, 5, of(p.stairs(), "facing", "south", "half", "bottom"));
    for (final int x : new int[] {9, 16}) {
      t.fill(x, 1, 6, x, 4, 6, of(p.log(), "axis", "y"));
    }
    t.fill(9, 5, 6, 16, 5, 7, of(p.roofSlab(), "type", "bottom"));
    for (int x = 10; x < 16; x++) {
      if (x != 12 && x != 13) {
        t.set(x, 2, 6, of(p.fence()));
      }
    }
  }

  private static void windows(final Template t, final WaystationPalette p, final String variant) {
    CabinFrame.window(t, 8, 3, Z0, "x", p.trap(), "north");
    CabinFrame.window(t, 17, 3, Z0, "x", p.trap(), "north");
    CabinFrame.window(t, 18, 3, Z1, "x", p.trap(), "south");
    CabinFrame.window(t, 8, 3, Z1, "x", p.trap(), "south");
    CabinFrame.window(t, 13, 3, Z1, "x", p.trap(), "south");
    CabinFrame.window(t, X0, 3, 12, "z", p.trap(), "west");
    Furnishing.banner(
        t,
        variant.equals("a") ? 12 : 13,
        5,
        Z0 - 1,
        "north",
        "black",
        List.of(
            new Furnishing.Pattern("rhombus", "yellow"), new Furnishing.Pattern("border", "gray")));
  }

  private static void chimney(final Template t, final WaystationPalette p) {
    final int cz = 11;
    t.fill(X1, 1, cz, X1 + 1, 12, cz + 2, of(p.base()));
    t.air(X1, 2, cz + 1, X1, 3, cz + 1);
    t.set(X1, 2, cz + 1, of("campfire", "lit", "true", "facing", "west", "signal_fire", "false"));
    t.set(X1 - 1, 2, cz, of(p.stairs(), "facing", "south", "half", "bottom"));
    t.set(X1 - 1, 2, cz + 2, of(p.stairs(), "facing", "north", "half", "bottom"));
  }

  private static void cellarStair(final Template t, final WaystationPalette p) {
    t.fill(7, 0, 14, 11, 0, 16, AIR);
    t.fill(7, 1, 14, 10, 1, 16, AIR);
    Stairs.flight(t, 7, 1, 14, 1, 0, 2, p.stairs(), 3, 0, 1, null, 3, null);
    t.fill(8, 2, 13, 11, 2, 13, of(p.fence()));
    t.set(11, 1, 16, of(p.planks()));
    t.fill(11, 2, 14, 11, 2, 16, of(p.fence()));
  }

  private static void barracks(final Template t, final WaystationPalette p, final String variant) {
    t.fill(16, 2, 14, 16, 5, 16, of(p.planks()));
    t.fill(17, 2, 13, 19, 5, 13, of(p.planks()));
    if (variant.equals("a")) {
      t.fill(17, 6, 13, 19, 9, 13, of(p.planks()));
    }
    t.fill(17, 6, 14, 19, 6, 16, of(p.planks()));
    Doors.door(t, 16, 2, 15, p.door(), "west", "left");
  }

  private static void markers(final Template t) {
    VaultFixtures.marker(t, 14, 2, 9, "turnkey_post");
    VaultFixtures.marker(t, 10, 2, 10, "turnkey_post");
    VaultFixtures.marker(t, 4, 1, 8, "bellringer_post");
    VaultFixtures.marker(t, 18, 2, 15, "barracks");
    VaultFixtures.marker(t, 12, 1, 4, "route");
    VaultFixtures.marker(t, 22, 1, 7, "route");
    VaultFixtures.marker(t, 4, 1, 15, "route");
    VaultFixtures.marker(t, 13, 1, 19, "route");
    VaultFixtures.marker(t, 13, 2, 7, "entrance");
  }

  private static void jigsaws(final Template t, final WaystationPalette p) {
    t.jigsaw(
        14,
        0,
        15,
        "down",
        "waystation_stairs",
        "waystation_cellar_top",
        NAMESPACE + "vault/waystation/cellar",
        of(p.base()),
        "aligned",
        "north",
        0);
    t.jigsaw(
        0,
        0,
        2,
        "west",
        "waystation_road",
        "waystation_road",
        Road.POOL,
        of(p.path()),
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        0,
        2,
        "east",
        "waystation_road",
        "waystation_road",
        Road.POOL,
        of(p.path()),
        "aligned",
        "north",
        0);
  }
}
