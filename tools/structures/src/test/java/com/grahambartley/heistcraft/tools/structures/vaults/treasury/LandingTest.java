package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LandingTest {

  @ParameterizedTest
  @CsvSource({
    "2, 10, 3, 'minecraft:blackstone_stairs[facing=west,half=bottom]'",
    "6, 6, 7, 'minecraft:blackstone_stairs[facing=west,half=bottom]'",
    "8, 5, 5, minecraft:blackstone",
    "8, 6, 2, minecraft:blackstone_wall",
    "9, 8, 8, minecraft:polished_basalt[axis=y]",
    "10, 7, 5, minecraft:air"
  })
  void stepsDownFromTheBridgeToAWalledFloor(
      final int x, final int y, final int z, final String state) {
    assertEquals(state, Landing.build("a").get(x, y, z));
  }

  @Test
  void hooksOntoTheFarEndOfTheBridge() {
    final Template t = Landing.build("b");
    assertEquals("vault/black_treasury/landing_b", t.path());
    assertEquals(new Pos(0, 10, 5), t.jigsaws().get(0).pos());
    assertEquals("treasury_bridge_far", t.jigsaws().get(0).target());
    assertEquals(List.of(new Pos(8, 6, 2)), t.exemptions().stream().map(e -> e.pos()).toList());
  }
}
