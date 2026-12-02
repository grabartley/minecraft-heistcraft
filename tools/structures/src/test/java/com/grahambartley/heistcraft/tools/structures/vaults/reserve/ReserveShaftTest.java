package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReserveShaftTest {

  @ParameterizedTest
  @CsvSource({
    "upper, minecraft:stone_bricks",
    "mid, minecraft:deepslate_bricks",
    "lower, minecraft:deepslate_bricks"
  })
  void buildsItsWallsFromTheRightStone(final String name, final String wall) {
    final Template t = ReserveShaft.build(name, "vault/x", "a");
    assertEquals(wall, t.get(0, 5, 0));
    assertEquals(ReserveShaft.SEG, t.sizeY());
  }

  @Test
  void joinsUpAndDownByJigsaw() {
    final Template t = ReserveShaft.build("mid", "vault/deep_reserve/shaft_lower", "a");
    assertEquals("up", t.jigsaws().get(0).facing());
    assertEquals("heistcraft:vault/deep_reserve/shaft_lower", t.jigsaws().get(1).pool());
  }

  @Test
  void onlyTheLowerShaftGrowsSculk() {
    assertTrue(
        ReserveShaft.build("lower", "p", "a").get(6, 5, 3).startsWith("minecraft:sculk_vein"));
    assertEquals("minecraft:sculk", ReserveShaft.build("lower", "p", "b").get(2, 8, 3));
    assertEquals("minecraft:air", ReserveShaft.build("mid", "p", "b").get(2, 8, 3));
  }
}
