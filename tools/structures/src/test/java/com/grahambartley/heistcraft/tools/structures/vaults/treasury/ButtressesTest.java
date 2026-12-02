package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ButtressesTest {

  private static Template buttress() {
    final Template t = new Template("test", 11, 14, 11);
    Buttresses.buttress(t, 5, 0, 0, 1, 1, 0, 5, 10);
    return t;
  }

  @ParameterizedTest
  @CsvSource({"1, 0, west", "-1, 0, east", "0, 1, north", "0, -1, south"})
  void facesBackTowardsTheWall(final int ox, final int oz, final String facing) {
    assertEquals(facing, Buttresses.facing(ox, oz));
  }

  @Test
  void rejectsADiagonalOutward() {
    assertThrows(IllegalArgumentException.class, () -> Buttresses.facing(1, 1));
  }

  @ParameterizedTest
  @CsvSource({
    "5, 10, 1, true",
    "4, 10, 1, false",
    "5, 6, 2, true",
    "4, 6, 1, true",
    "5, 4, 1, true",
    "5, 3, 2, true",
    "5, 2, 3, true",
    "5, 1, 4, true"
  })
  void thickensTowardsTheFootAndStepsOutBelow(
      final int x, final int y, final int z, final boolean stone) {
    if (stone) {
      assertNotNull(buttress().get(x, y, z));
    } else {
      assertNull(buttress().get(x, y, z));
    }
  }

  @Test
  void capsTheTopWithAStair() {
    assertEquals(
        "minecraft:polished_blackstone_brick_stairs[facing=north,half=bottom]",
        buttress().get(5, 11, 1));
  }
}
