package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class VaultRoomTest {

  private static final String PATH = "vault_rooms/waystation/end/vault_room";

  @ParameterizedTest
  @CsvSource({
    "a, heistcraft:reinforced_stone_bricks, minecraft:polished_andesite",
    "b, heistcraft:reinforced_deepslate_bricks, minecraft:polished_deepslate"
  })
  void buildsTheShellAndFloorForEachVariant(
      final String variant, final String shell, final String floor) {
    final Template t = VaultRoom.build(PATH, variant);
    assertEquals(List.of(15, 7, 12), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertEquals(shell, t.get(0, 0, 0));
    assertEquals(floor, t.get(2, 1, 2));
    assertEquals(shell, t.jigsaws().get(0).finalState());
  }

  @ParameterizedTest
  @CsvSource({
    "a, box_ordinary, 7, 2, 1",
    "a, box_bonus, 10, 2, 2",
    "a, box_top, 13, 2, 5",
    "b, box_ordinary, 6, 2, 10",
    "b, box_bonus, 10, 2, 10",
    "b, box_top, 13, 2, 6",
    "a, lamp, 7, 5, 5",
    "b, lamp, 7, 5, 5"
  })
  void placesDepositBoxesAndTheLamp(
      final String variant, final String kind, final int x, final int y, final int z) {
    assertTrue(
        VaultRoom.build(PATH, variant).fixtures().contains(Fixture.at(kind, new Pos(x, y, z))));
  }

  @ParameterizedTest
  @CsvSource({
    "a, 3, 2, 1,"
        + " 'minecraft:iron_trapdoor[facing=south,half=bottom,open=true,powered=false,waterlogged=false]'",
    "b, 3, 3, 10,"
        + " 'minecraft:iron_trapdoor[facing=north,half=bottom,open=true,powered=false,waterlogged=false]'",
    "a, 4, 3, 2, minecraft:stone_bricks",
    "b, 9, 5, 9, minecraft:deepslate_bricks",
    "a, 12, 3, 4, minecraft:iron_bars",
    "b, 11, 3, 2, minecraft:iron_bars",
    "a, 0, 3, 6, minecraft:air",
    "a, 0, 2, 5, 'heistcraft:sealed_door_seed[facing=east,height=3,metal=gold,width=2]'",
    "a, 11, 5, 5, 'minecraft:soul_lantern[hanging=true]'"
  })
  void furnishesTheVault(
      final String variant, final int x, final int y, final int z, final String state) {
    assertEquals(state, VaultRoom.build(PATH, variant).get(x, y, z));
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void holdsOneCrewBoxAndItsTwoKeyholes(final String variant) {
    final List<String> kinds =
        VaultRoom.build(PATH, variant).fixtures().stream().map(Fixture::kind).toList();
    assertEquals(1, kinds.stream().filter("crew_box"::equals).count());
    assertEquals(2, kinds.stream().filter("twin_keyhole"::equals).count());
  }
}
