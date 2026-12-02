package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultStairTest {

  @Test
  void isTallEnoughForNineFlights() {
    final Template t = VaultStair.build("a");
    assertEquals(List.of(9, 34, 9), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
  }

  @ParameterizedTest
  @CsvSource({
    "a, 1, 1, 3, minecraft:polished_andesite",
    "b, 1, 1, 3, minecraft:polished_deepslate",
    "a, 4, 10, 4, minecraft:stone_bricks",
    "b, 4, 10, 4, minecraft:deepslate_bricks",
    "a, 8, 28, 2, minecraft:sea_lantern",
    "a, 0, 7, 2, minecraft:sea_lantern",
    "a, 1, 28, 1, minecraft:smooth_stone",
    "a, 3, 28, 1, 'minecraft:stone_brick_stairs[facing=west,half=bottom,shape=straight]'",
    "a, 0, 30, 2, minecraft:air",
    "b, 8, 3, 1, minecraft:air"
  })
  void spiralsDownBetweenLights(
      final String variant, final int x, final int y, final int z, final String state) {
    assertEquals(state, VaultStair.build(variant).get(x, y, z));
  }

  @Test
  void opensOntoTheVaultRoom() {
    final Template t = VaultStair.build("b");
    assertTrue(t.fixtures().contains(Fixture.at("way_out", new Pos(7, 2, 2))));
    assertEquals(new Pos(0, 28, 1), t.jigsaws().get(0).pos());
    assertEquals(new Pos(8, 1, 1), t.jigsaws().get(1).pos());
    assertEquals("heistcraft:vault/waystation/vault_room", t.jigsaws().get(1).pool());
  }
}
