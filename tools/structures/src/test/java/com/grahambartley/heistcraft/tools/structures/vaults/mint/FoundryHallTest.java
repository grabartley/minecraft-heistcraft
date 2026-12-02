package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FoundryHallTest {

  private final Template t = new Template("x", FoundryHall.W, FoundryHall.H, FoundryHall.D);

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "3|minecraft:blast_furnace[facing=south,lit=true]",
        "4|minecraft:magma_block",
        "5|minecraft:air"
      })
  void linesTheNorthWallWithFurnacesAndMagmaButNotAtPillars(final int x, final String state) {
    FoundryHall.shell(t);
    FoundryHall.furnaces(t);
    assertEquals(state, t.get(x, 2, 1));
  }

  @Test
  void carriesLavaOverheadInAChannel() {
    FoundryHall.lavaChannel(t);
    assertEquals("minecraft:lava", t.get(10, 13, 12));
    assertEquals("minecraft:lava_cauldron", t.get(10, 10, 12));
  }

  @Test
  void theOfficeStairClimbsEast() {
    FoundryHall.officeStair(t);
    assertTrue(
        t.get(25, 5, 4).startsWith("minecraft:polished_blackstone_brick_stairs[facing=east"));
    assertEquals("minecraft:deepslate_bricks", t.get(25, 4, 4));
  }

  @Test
  void sootDarkensTheFloorAndWalls() {
    FoundryHall.soot(t);
    assertEquals("minecraft:smooth_basalt", t.get(12, 1, 15));
    assertTrue(t.cells().values().stream().anyMatch("minecraft:blackstone"::equals));
  }
}
