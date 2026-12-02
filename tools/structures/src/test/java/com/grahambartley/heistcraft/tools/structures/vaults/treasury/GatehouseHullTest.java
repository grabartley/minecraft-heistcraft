package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GatehouseHullTest {

  private static Template hull() {
    final Template t = new Template("test", GatehouseGrid.W, GatehouseGrid.H, GatehouseGrid.D);
    GatehouseHull.build(t);
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "6, 14, 5, minecraft:polished_blackstone",
    "6, 15, 17, minecraft:air",
    "6, 19, 15, minecraft:gilded_blackstone",
    "6, 25, 5, minecraft:polished_basalt[axis=z]",
    "10, 25, 5, minecraft:polished_basalt[axis=x]",
    "10, 28, 4, 'minecraft:polished_blackstone_brick_stairs[facing=south,half=top]'",
    "5, 28, 10, 'minecraft:polished_blackstone_brick_stairs[facing=east,half=top]'",
    "12, 23, 5, minecraft:shroomlight",
    "12, 21, 5, minecraft:iron_bars",
    "0, 15, 15, minecraft:blackstone_wall",
    "0, 14, 17, minecraft:polished_blackstone",
    "20, 20, 20, minecraft:air"
  })
  void raisesTheHullWithItsGatesAndEaves(
      final int x, final int y, final int z, final String state) {
    assertEquals(state, hull().get(x, y, z));
  }

  @Test
  void noSlitOpensAtTheFarCorner() {
    assertNotEquals("minecraft:shroomlight", hull().get(30, 23, 5));
  }

  @Test
  void everyGateRailIsExempt() {
    final long rails =
        hull().exemptions().stream()
            .filter(e -> e.rule().equals("BARRIER_NO_REASON") && e.pos().y() == 15)
            .count();
    assertEquals(12, rails);
  }
}
