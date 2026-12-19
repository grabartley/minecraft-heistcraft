package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class VaultHallTest {

  @ParameterizedTest
  @CsvSource({"a, minecraft:polished_andesite", "b, minecraft:polished_deepslate"})
  void runsACorridorFromTheStairToTheEndRoom(final String variant, final String floor) {
    final Template t = VaultHall.build(variant);
    assertEquals("vault/waystation/vault_hall_" + variant, t.path());
    assertEquals(List.of(16, 7, 5), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertEquals(floor, t.get(5, 1, 1));
    assertEquals("minecraft:smooth_stone", t.get(5, 1, 2));
    assertEquals("minecraft:air", t.get(5, 3, 2));
    assertEquals("minecraft:stone_bricks", t.get(5, 3, 0));
  }

  @ParameterizedTest
  @CsvSource({"0, 2, 2", "0, 4, 3", "15, 2, 2", "15, 4, 3", "6, 2, 0", "7, 4, 0"})
  void opensTheThreeDoorways(final int x, final int y, final int z) {
    assertEquals("minecraft:air", VaultHall.build("a").get(x, y, z));
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void offersTheEndAndSideSocketsAndHangsALamp(final String variant) {
    final Template t = VaultHall.build(variant);
    final List<Jigsaw> jigsaws = t.jigsaws();
    assertEquals(new Pos(0, 1, 2), jigsaws.get(0).pos());
    assertEquals("waystation_hall", jigsaws.get(0).name());
    assertEquals(new Pos(15, 1, 2), jigsaws.get(1).pos());
    assertEquals("east", jigsaws.get(1).facing());
    assertEquals("heistcraft:vault_rooms/waystation/end", jigsaws.get(1).pool());
    assertEquals(new Pos(6, 1, 0), jigsaws.get(2).pos());
    assertEquals("north", jigsaws.get(2).facing());
    assertEquals("heistcraft:vault_rooms/waystation/side", jigsaws.get(2).pool());
    assertTrue(t.fixtures().contains(Fixture.at("lamp", new Pos(8, 5, 2))));
  }
}
