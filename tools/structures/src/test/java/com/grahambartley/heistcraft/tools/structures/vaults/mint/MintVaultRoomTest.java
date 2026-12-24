package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MintVaultRoomTest {

  @Test
  void seedsAnIronDoorAndRisesToTheReservoir() {
    final Template t = MintVaultRoom.build("a");
    assertEquals(
        "heistcraft:sealed_door_seed[facing=east,height=3,metal=iron,width=2]", t.get(0, 2, 8));
    assertEquals("heistcraft:vault/mint/reservoir", t.jigsaws().get(1).pool());
  }

  @Test
  void hasSevenFluidSourcesAndSixBoxes() {
    final List<String> kinds =
        MintVaultRoom.build("b").fixtures().stream().map(Fixture::kind).toList();
    assertEquals(7, kinds.stream().filter("fluid_source"::equals).count());
    assertEquals(7, kinds.stream().filter(k -> k.startsWith("box_")).count());
  }

  @Test
  void fillsEmptyWallSpaceWithLockers() {
    assertTrue(MintVaultRoom.build("a").get(2, 4, 1).startsWith("minecraft:iron_trapdoor["));
  }

  @Test
  void leavesTheTopBoxRoomToOpen() {
    assertEquals("minecraft:air", MintVaultRoom.build("a").get(23, 3, 9));
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void holdsOneCrewBoxAndItsTwoKeyholes(final String variant) {
    final List<String> kinds =
        MintVaultRoom.build(variant).fixtures().stream().map(Fixture::kind).toList();
    assertEquals(1, kinds.stream().filter("crew_box"::equals).count());
    assertEquals(2, kinds.stream().filter("twin_keyhole"::equals).count());
  }
}
