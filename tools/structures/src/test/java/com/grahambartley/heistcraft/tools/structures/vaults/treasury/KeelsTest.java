package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KeelsTest {

  private static Template keel() {
    final Template t = new Template("test", 10, 10, 10);
    Keels.hullKeel(t, 0, 9, 0, 9, 8, 3);
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "0, 8, 0, minecraft:polished_basalt[axis=y]",
    "0, 8, 6, minecraft:polished_basalt[axis=y]",
    "1, 7, 5, minecraft:polished_basalt[axis=y]",
    "0, 7, 0, ",
    "2, 6, 2, ",
    "4, 7, 4, minecraft:gilded_blackstone",
    "4, 3, 4, minecraft:gilded_blackstone",
    "5, 5, 4, minecraft:blackstone",
    "7, 7, 4, minecraft:blackstone",
    "6, 5, 4, ",
    "4, 2, 4, "
  })
  void narrowsRowByRowDownToAGildedFin(final int x, final int y, final int z, final String state) {
    assertEquals(state, keel().get(x, y, z));
  }

  @Test
  void theInnerRowIsSolidStone() {
    assertNotNull(keel().get(3, 6, 3));
    assertNotNull(keel().get(6, 6, 6));
  }
}
