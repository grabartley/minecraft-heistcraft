package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChainRigTest {

  private static Template chain() {
    final Template t = new Template("test", 11, 10, 11);
    t.set(6, 0, 5, "stone");
    ChainRig.heavyChain(t, 5, 5, 0, 7);
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "4, 0, 5, minecraft:chain[axis=x]",
    "5, 0, 5, minecraft:chain[axis=x]",
    "6, 0, 5, minecraft:stone",
    "4, 1, 5, minecraft:chain[axis=y]",
    "5, 1, 5, ",
    "5, 3, 5, minecraft:chain[axis=z]",
    "5, 4, 4, minecraft:chain[axis=y]",
    "5, 4, 5, minecraft:chain[axis=x]",
    "5, 6, 5, minecraft:chain[axis=x]",
    "5, 7, 5, minecraft:chain[axis=z]",
    "5, 8, 5, "
  })
  void linksAlternateAxesAndNeverOverwrite(
      final int x, final int y, final int z, final String state) {
    assertEquals(state, chain().get(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({
    "13, 9, 10, true",
    "13, 9, 13, false",
    "13, 10, 12, false",
    "13, 11, 12, true",
    "13, 13, 13, true",
    "13, 14, 10, false"
  })
  void anchorsSpreadAsTheyRise(final int x, final int y, final int z, final boolean stone) {
    final Template t = new Template("test", 21, 20, 21);
    ChainRig.anchor(t, 10, 10, 9);
    assertEquals(stone, t.get(x, y, z) != null);
  }

  @Test
  void anchorsRestOnAGildedCross() {
    final Template t = new Template("test", 21, 20, 21);
    ChainRig.anchor(t, 10, 10, 9);
    assertEquals("minecraft:gilded_blackstone", t.get(12, 8, 10));
    assertEquals("minecraft:gilded_blackstone", t.get(10, 8, 8));
    assertNull(t.get(13, 8, 10));
  }

  @ParameterizedTest
  @CsvSource({"9, 2, 3, true", "9, 2, 7, true", "10, 2, 3, false", "9, 1, 3, false"})
  void beamsCarryLightsEveryNinthColumn(
      final int x, final int y, final int z, final boolean light) {
    final Template t = new Template("test", 12, 6, 9);
    ChainRig.beam(t, 9, 10, 5, 1);
    assertNotNull(t.get(x, y, z));
    assertEquals(light, "minecraft:shroomlight".equals(t.get(x, y, z)));
  }
}
