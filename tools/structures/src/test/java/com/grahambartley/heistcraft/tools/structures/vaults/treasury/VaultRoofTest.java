package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultRoofTest {

  @ParameterizedTest
  @CsvSource({
    "11, 2, 9, minecraft:iron_bars",
    "11, 4, 9, minecraft:shroomlight",
    "9, 5, 9, minecraft:polished_blackstone_brick_wall",
    "15, 10, 21, minecraft:iron_bars",
    "0, 1, 0, minecraft:polished_blackstone_brick_wall",
    "17, 19, 17, minecraft:polished_blackstone_slab[type=bottom]"
  })
  void stepsUpInLitTiersToACentralTower(final int x, final int y, final int z, final String state) {
    assertEquals(state, VaultRoof.build("a").get(x, y, z));
  }

  @Test
  void anchorsFourChainsUnderTheBeams() {
    final Template t = VaultRoof.build("a");
    assertEquals(List.of(35, 53, 35), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertEquals("minecraft:gilded_blackstone", t.get(5, 46, 5));
    assertNotNull(t.get(5, 48, 5));
  }

  @Test
  void sitsOnTheVaultRoomTop() {
    final Template t = VaultRoof.build("b");
    assertEquals(new Pos(17, 0, 17), t.jigsaws().get(0).pos());
    assertEquals("treasury_room_top", t.jigsaws().get(0).target());
  }
}
