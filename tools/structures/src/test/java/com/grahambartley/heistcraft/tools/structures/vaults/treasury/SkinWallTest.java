package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkinWallTest {

  private static Template face() {
    final Template t = new Template("test", 10, 36, 8);
    SkinWall.face(t, 10);
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "0, 32, 0, minecraft:polished_blackstone_brick_wall",
    "0, 32, 2, minecraft:polished_blackstone_brick_wall",
    "1, 32, 0, ",
    "0, 15, 1, minecraft:polished_basalt[axis=x]",
    "0, 24, 1, minecraft:polished_basalt[axis=x]",
    "3, 31, 2, 'minecraft:polished_blackstone_brick_stairs[facing=north,half=top]'",
    "1, 4, 0, ",
    "1, 4, 1, "
  })
  void topsTheFaceWithBattlementsAndBands(
      final int x, final int y, final int z, final String state) {
    assertEquals(state, face().get(x, y, z));
  }

  @Test
  void raggedCoursesHangBelowTheBase() {
    final Template t = face();
    assertNotNull(t.get(1, 5, 0));
    assertNotNull(t.get(3, 4, 0));
    assertNull(t.get(0, 0, 0));
  }

  @ParameterizedTest
  @CsvSource({
    "11, 1, minecraft:iron_bars",
    "14, 1, minecraft:iron_bars",
    "15, 1, minecraft:shroomlight",
    "14, 0, minecraft:shroomlight",
    "22, 1, minecraft:shroomlight"
  })
  void baySlitsAreLitAboveAndOutside(final int y, final int z, final String state) {
    final Template t = new Template("test", 10, 36, 8);
    SkinWall.baySlits(t, 3);
    assertEquals(state, t.get(3, y, z));
  }
}
