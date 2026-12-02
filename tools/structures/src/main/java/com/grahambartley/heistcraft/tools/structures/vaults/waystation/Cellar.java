package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.Stairs;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;

final class Cellar {

  static final int W = 15;
  static final int H = 8;
  static final int D = 13;
  static final Map<String, Object> LEDGER =
      Books.writtenBook(
          "Toll Ledger", Books.LORE_AUTHOR, Books.ledgerPages(CabinRooms.PLACE, 1, 2, 3));

  private Cellar() {}

  static Template build(final String variant) {
    final Template t = new Template("vault/waystation/cellar_" + variant, W, H, D);
    t.shell(0, 0, 0, W - 1, H - 1, D - 1, of("stone_bricks"), of("cobblestone"), null);
    t.fill(1, 1, 1, W - 2, 1, D - 2, "cobblestone");
    t.fill(0, H - 1, 0, W - 1, H - 1, D - 1, "stone");
    for (int x = 3; x < W - 1; x += 4) {
      t.fill(x, 6, 1, x, 6, D - 2, of("stripped_spruce_log", "axis", "z"));
    }
    stairwell(t);
    study(t);
    if (variant.equals("b")) {
      t.fill(1, 2, 4, 1, 3, 7, "bookshelf");
      t.fill(2, 2, 5, 3, 2, 6, of("spruce_slab", "type", "top"));
      Furnishing.decor(t, 2, 3, 5, "ledger_stack", "east");
      Furnishing.decor(t, 3, 3, 6, "coin_tray", "east");
      t.set(4, 2, 6, of("spruce_slab", "type", "bottom"));
      t.fill(10, 2, 8, 12, 2, 8, "barrel");
    } else {
      t.fill(1, 2, 5, 2, 2, 7, "barrel");
      t.set(1, 3, 6, "barrel");
      t.fill(10, 2, 9, 12, 2, 9, of("spruce_slab", "type", "top"));
      Furnishing.decor(t, 10, 3, 9, "coin_tray", "north");
      Furnishing.decor(t, 12, 3, 9, "ledger_stack", "north");
      t.set(11, 2, 8, of("spruce_slab", "type", "bottom"));
    }
    t.set(4, 5, 5, of("lantern", "hanging", "true"));
    t.set(11, 5, 4, of("lantern", "hanging", "true"));
    t.air(W - 1, 2, 5, W - 1, 4, 6);
    VaultFixtures.lamp(t, 11, 5, 7);
    VaultFixtures.marker(t, 12, 2, 6, "way_out");
    VaultFixtures.marker(t, 8, 2, 6, "way_out");
    t.jigsaw(
        8,
        H - 1,
        10,
        "up",
        "waystation_cellar_top",
        "waystation_stairs",
        Template.EMPTY_POOL,
        "minecraft:stone",
        "aligned",
        "north",
        0);
    t.jigsaw(
        W - 1,
        1,
        5,
        "east",
        "waystation_stair_door",
        "waystation_stair_top",
        NAMESPACE + "vault/waystation/vault_stair",
        of("stone_bricks"),
        "aligned",
        "north",
        0);
    return t;
  }

  private static void stairwell(final Template t) {
    Stairs.flight(t, 3, 7, 10, 1, 0, 6, "stone_brick_stairs", 2, 0, 1, null, 4, null);
    t.fill(1, 2, 9, 9, 6, 9, AIR);
    for (int x = 3; x < 9; x++) {
      final int y = 7 - (x - 3);
      for (int yy = 1; yy < y; yy++) {
        t.set(x, yy, 10, of("stone_bricks"));
        t.set(x, yy, 11, of("stone_bricks"));
      }
    }
    t.air(1, 2, 10, 2, 5, 11);
    t.fill(1, 2, 10, 2, 2, 11, "barrel");
  }

  private static void study(final Template t) {
    t.fill(5, 2, 1, 9, 2, 1, of("spruce_slab", "type", "top"));
    Books.lectern(t, 7, 2, 2, "south", LEDGER);
    t.set(5, 3, 1, of("candle", "candles", 2, "lit", "true"));
    t.set(9, 3, 1, "flower_pot");
    t.set(7, 2, 3, of("spruce_stairs", "facing", "north", "half", "bottom"));
    t.fill(1, 2, 1, 2, 2, 2, "barrel");
    t.set(1, 3, 1, "barrel");
    t.set(1, 3, 2, of("spruce_trapdoor", "facing", "north", "half", "bottom"));
    t.fill(12, 2, 1, 13, 3, 1, "bookshelf");
    t.set(11, 2, 1, of("chiseled_bookshelf", "facing", "south"));
  }
}
