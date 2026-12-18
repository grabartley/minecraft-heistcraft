package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Jigsaw;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BridgeTest {

  @ParameterizedTest
  @CsvSource({
    "0, 2, smooth_basalt",
    "2, 2, minecraft:basalt[axis=y]",
    "3, 2, minecraft:polished_basalt[axis=y]",
    "4, 2, blackstone"
  })
  void cyclesTheAshPaving(final int x, final int z, final String state) {
    assertEquals(state, Bridge.ash(x, z));
  }

  @ParameterizedTest
  @CsvSource({"a, minecraft:basalt[axis=y]", "b, minecraft:air"})
  void variantBLosesDeckStones(final String variant, final String state) {
    assertEquals(state, Bridge.build(variant).get(17, 10, 3));
  }

  @Test
  void standsOnLanternTopPiers() {
    final Template t = Bridge.build("a");
    assertEquals("minecraft:polished_blackstone_bricks", t.get(12, 0, 2));
    assertEquals("minecraft:soul_lantern[hanging=false]", t.get(12, 14, 6));
    assertEquals("minecraft:blackstone", t.get(18, 9, 4));
  }

  @Test
  void joinsTheGateAndTheLanding() {
    final Template t = Bridge.build("a");
    assertEquals(List.of(48, 18, 9), List.of(t.sizeX(), t.sizeY(), t.sizeZ()));
    assertEquals(
        List.of(
            new Jigsaw(
                new Pos(0, 10, 4),
                "west",
                "treasury_bridge",
                "treasury_gate",
                "minecraft:empty",
                "minecraft:smooth_basalt"),
            new Jigsaw(
                new Pos(47, 10, 4),
                "east",
                "treasury_bridge_far",
                "treasury_landing",
                "heistcraft:vault/black_treasury/landing",
                "minecraft:smooth_basalt")),
        t.jigsaws());
  }

  @Test
  void clearsRockFromItsWholeBox() {
    final Template t = Bridge.build("a");
    assertEquals("minecraft:air", t.get(5, 0, 0));
    assertEquals("minecraft:air", t.get(5, Bridge.H - 1, Bridge.D - 1));
  }
}
