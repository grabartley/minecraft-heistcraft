package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TowersTest {

  private static Template tower(final boolean spire) {
    final Template t = new Template("test", 21, 40, 21);
    if (spire) {
      Towers.tower(t, 10, 10, 3, 10, 20);
    } else {
      Towers.flatTower(t, 10, 10, 3, 10, 20);
    }
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "18, minecraft:polished_basalt[axis=y]",
    "21, minecraft:polished_blackstone_slab[type=bottom]",
    "22, minecraft:blackstone",
    "23, minecraft:blackstone",
    "24, minecraft:polished_blackstone_bricks",
    "25, minecraft:blackstone",
    "26, minecraft:blackstone",
    "27, minecraft:gilded_blackstone",
    "28, minecraft:gilded_blackstone",
    "29, minecraft:polished_blackstone_wall",
    "30, minecraft:polished_blackstone_wall"
  })
  void stacksTrimCapAndSpireUpTheCentre(final int y, final String state) {
    assertEquals(state, tower(true).get(10, y, 10));
  }

  @ParameterizedTest
  @CsvSource({
    "13, minecraft:iron_bars",
    "14, minecraft:iron_bars",
    "15, minecraft:iron_bars",
    "16, minecraft:shroomlight"
  })
  void cutsALitSlitInEachFace(final int y, final String state) {
    final Template t = tower(true);
    assertEquals(state, t.get(13, y, 10));
    assertEquals(state, t.get(10, y, 7));
  }

  @Test
  void theCapReachesOneBeyondTheShaft() {
    assertEquals("minecraft:polished_blackstone_slab[type=bottom]", tower(true).get(14, 21, 10));
  }

  @Test
  void withoutASpireNothingRisesAboveTheCap() {
    final Template t = tower(false);
    assertNull(t.get(10, 22, 10));
    assertEquals("minecraft:polished_blackstone_slab[type=bottom]", t.get(10, 21, 10));
  }

  @Test
  void theDefaultTowerHasASpire() {
    final Template t = new Template("test", 21, 40, 21);
    Towers.tower(t, 10, 10, 3, 10, 20);
    assertEquals("minecraft:gilded_blackstone", t.get(10, 28, 10));
  }
}
