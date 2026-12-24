package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultRoomTest {

  private static long count(final String kind) {
    return VaultRoom.build("a").fixtures().stream().map(Fixture::kind).filter(kind::equals).count();
  }

  @ParameterizedTest
  @CsvSource({
    "drop_floor, 56",
    "door_seed, 1",
    "box_ordinary, 4",
    "box_bonus, 1",
    "box_top, 1",
    "crew_box, 1",
    "twin_keyhole, 2",
    "boss_post, 1",
    "chain, 4",
    "lamp, 3"
  })
  void placesEveryFixture(final String kind, final long expected) {
    assertEquals(expected, count(kind));
  }

  @Test
  void sealsANetheriteDoorInTheFrontWall() {
    final Template t = VaultRoom.build("a");
    assertEquals(
        new Fixture("door_seed", new Pos(17, 9, 0), "south", "netherite", 3, 4),
        t.fixtures().stream().filter(f -> f.kind().equals("door_seed")).findFirst().orElseThrow());
    assertEquals("minecraft:air", t.get(15, 9, 0));
    assertEquals("minecraft:air", t.get(17, 12, 0));
  }

  @ParameterizedTest
  @CsvSource({
    "1, 1, 2, minecraft:polished_blackstone_bricks",
    "16, 2, 16, minecraft:lava",
    "0, 0, 0, heistcraft:reinforced_blackstone",
    "2, 10, 31, 'minecraft:iron_trapdoor[facing=north,half=bottom,open=true,powered=false,waterlogged=false]'",
    "9, 9, 28, minecraft:polished_blackstone_slab[type=bottom]",
    "1, 8, 6, minecraft:gilded_blackstone"
  })
  void floodsTheFloorWithLavaUnderADropFloor(
      final int x, final int y, final int z, final String state) {
    assertEquals(state, VaultRoom.build("b").get(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({"16, 11", "15, 10", "15, 11", "17, 10", "17, 11"})
  void leavesTheTopBoxRoomToOpen(final int x, final int y) {
    assertEquals("minecraft:air", VaultRoom.build("a").get(x, y, 31));
  }

  @Test
  void opensJigsawsOnEveryFace() {
    assertEquals(
        List.of("north", "east", "west", "south", "down", "up"),
        VaultRoom.build("a").jigsaws().stream().map(Jigsaw::facing).toList());
  }
}
