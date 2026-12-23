package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.AIR;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;
import static com.grahambartley.heistcraft.tools.structures.template.BlockState.of;
import static com.grahambartley.heistcraft.tools.structures.vaults.mint.FoundryHall.D;
import static com.grahambartley.heistcraft.tools.structures.vaults.mint.FoundryHall.H;
import static com.grahambartley.heistcraft.tools.structures.vaults.mint.FoundryHall.W;

import com.grahambartley.heistcraft.tools.structures.decor.Books;
import com.grahambartley.heistcraft.tools.structures.decor.Furnishing;
import com.grahambartley.heistcraft.tools.structures.decor.VaultFixtures;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.Map;

final class Foundry {

  static final Map<String, Object> PAY =
      Books.writtenBook("Pour Log", Books.LORE_AUTHOR, Books.ledgerPages("mint", 1, 2));

  private Foundry() {}

  static Template build(final String variant) {
    final boolean a = variant.equals("a");
    final Template t = new Template("vault/mint/foundry_" + variant, W, H, D);
    FoundryHall.shell(t);
    FoundryHall.furnaces(t);
    FoundryHall.lavaChannel(t);
    FoundryHall.catwalk(t);
    FoundryHall.officeStair(t);
    ForemansOffice.build(t, H, variant);
    FoundryWorkshop.crucible(t, 13, 16);
    if (a) {
      FoundryWorkshop.crucible(t, 22, 14);
    } else {
      FoundryWorkshop.crucible(t, 8, 15);
    }
    FoundryWorkshop.castingTable(t);
    FoundryWorkshop.assayBench(t);
    FoundryWorkshop.mouldBench(t, 14, 19, 3, "south");
    FoundryWorkshop.mouldBench(t, 30, 35, 3, "north");
    FoundryWorkshop.fuelStore(t, variant);
    OreLine.build(t, variant);
    t.set(16, 2, 15, "smithing_table");
    t.set(16, 2, 4, of("anvil", "facing", "east"));
    t.fill(6, 2, 16, 6, 2, 17, a ? of("water_cauldron", "level", "3") : "cauldron");
    FoundryHall.soot(t);
    for (final int x : new int[] {10, 18, 26, 34}) {
      if (AIR.equals(t.get(x, 10, 12))) {
        t.set(x, 10, 12, of("chain", "axis", "y"));
      }
    }
    CrewRoom.walls(t, H);
    CrewRoom.furnish(t, variant);
    VaultFixtures.marker(t, 5, 2, 21, "barracks");
    t.air(0, 2, 11, 0, 5, 13);
    Books.lectern(t, 12, 2, 8, "south", PAY);
    Furnishing.decor(t, 27, 3, 17, "coin_tray", "west");
    Furnishing.decor(t, 27, 3, 19, "coin_tray", "west");
    t.set(13, 2, 9, "barrel");
    Furnishing.decor(t, 13, 3, 9, "ledger_stack", "north");
    bells(t);
    lamps(t);
    markers(t);
    shaftAndJigsaws(t);
    return t;
  }

  private static void bells(final Template t) {
    t.fill(37, 6, 7, 37, 7, 7, of("chain", "axis", "y"));
    VaultFixtures.bell(t, 37, 5, 7, "east", "ceiling");
    VaultFixtures.bellPull(t, new Pos(37, 5, 7), 37, 3, 7, "south", 5);
    VaultFixtures.bellPull(t, new Pos(13, 5, 7), 13, 3, 7, "south", 5);
    VaultFixtures.bell(t, 13, 5, 7, "east", "ceiling");
    t.fill(13, 6, 7, 13, 7, 7, of("chain", "axis", "y"));
  }

  private static void lamps(final Template t) {
    VaultFixtures.lamp(t, 14, 7, 15);
    t.set(14, 8, 15, of("chain", "axis", "y"));
    VaultFixtures.lamp(t, 30, 7, 15);
    t.set(30, 8, 15, of("chain", "axis", "y"));
    t.fill(14, 9, 15, 14, 15, 15, of("chain", "axis", "y"));
    t.fill(30, 9, 15, 30, 15, 15, of("chain", "axis", "y"));
    VaultFixtures.lamp(t, 38, 5, 12);
    t.fill(38, 6, 12, 38, 11, 12, of("chain", "axis", "y"));
  }

  private static void markers(final Template t) {
    VaultFixtures.marker(t, 24, 2, 11, "route");
    VaultFixtures.marker(t, 10, 2, 14, "route");
    VaultFixtures.marker(t, 35, 2, 11, "route");
    VaultFixtures.marker(t, 17, 2, 7, "route");
    VaultFixtures.marker(t, 8, 2, 10, "turnkey_post");
    VaultFixtures.marker(t, 16, 2, 9, "turnkey_post");
    VaultFixtures.marker(t, 32, 2, 10, "turnkey_post");
    VaultFixtures.marker(t, 26, 2, 11, "bellringer_post");
    VaultFixtures.marker(t, 36, 2, 8, "bailiff_post");
    VaultFixtures.marker(t, 3, 2, 11, "entrance");
    VaultFixtures.box(t, 1, 2, 6, "east", "rescue");
    VaultFixtures.marker(t, 2, 2, 11, "way_out");
    VaultFixtures.marker(t, 7, 2, 11, "way_out");
  }

  private static void shaftAndJigsaws(final Template t) {
    t.air(2, H - 1, 2, 4, H - 1, 4);
    t.fill(2, H - 2, 2, 4, H - 2, 4, AIR);
    t.fill(3, 2, 3, 3, H - 1, 3, AIR);
    VaultFixtures.marker(t, 3, 2, 3, "vent_way");
    for (int y = 2; y < H; y++) {
      t.set(3, y, 4, of("ladder", "facing", "north"));
    }
    for (int y = 2; y < H - 1; y++) {
      t.set(3, y, 5, "deepslate_bricks");
    }
    t.jigsaw(
        3,
        H - 1,
        3,
        "up",
        "mint_foundry_top",
        "mint_vent_bottom",
        "minecraft:empty",
        "minecraft:air",
        "aligned",
        "north",
        0);
    t.jigsaw(
        0,
        1,
        12,
        "west",
        "mint_adit_in",
        "mint_adit_out",
        NAMESPACE + "vault/mint/adit",
        "minecraft:stone_bricks",
        "aligned",
        "north",
        0);
    t.air(W - 1, 2, 11, W - 1, 4, 12);
    t.jigsaw(
        W - 1,
        1,
        12,
        "east",
        "mint_room_door",
        "mint_room",
        NAMESPACE + "vault/mint/vault_room",
        "minecraft:stone_bricks",
        "aligned",
        "north",
        0);
  }
}
