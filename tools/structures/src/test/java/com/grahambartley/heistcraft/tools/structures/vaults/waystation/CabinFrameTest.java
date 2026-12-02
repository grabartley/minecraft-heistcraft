package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CabinFrameTest {

  private static Template walls() {
    final Template t = new Template("test", 12, 8, 8);
    CabinFrame.walls(t, WaystationPalette.BIOMES.get("plains"), 1, 9, 1, 6, 2, 5);
    return t;
  }

  @ParameterizedTest
  @CsvSource({
    "1, 3, 1, 'minecraft:oak_log[axis=y]'",
    "5, 3, 1, 'minecraft:oak_log[axis=y]'",
    "9, 3, 6, 'minecraft:oak_log[axis=y]'",
    "3, 3, 1, minecraft:oak_planks",
    "1, 3, 3, minecraft:oak_planks",
    "3, 2, 1, 'minecraft:oak_log[axis=x]'",
    "3, 5, 6, 'minecraft:oak_log[axis=x]'",
    "1, 5, 3, 'minecraft:oak_log[axis=z]'",
    "4, 3, 3, minecraft:air"
  })
  void framesPlankWallsWithLogs(final int x, final int y, final int z, final String state) {
    assertEquals(state, walls().get(x, y, z));
  }

  @ParameterizedTest
  @CsvSource({
    "x, north, 2, 4, 1, 'minecraft:oak_trapdoor[facing=west,half=top,open=true]'",
    "x, north, 4, 4, 1, 'minecraft:oak_trapdoor[facing=east,half=top,open=true]'",
    "z, west, 2, 4, 1, 'minecraft:oak_trapdoor[facing=north,half=top,open=true]'",
    "z, west, 2, 4, 3, 'minecraft:oak_trapdoor[facing=south,half=top,open=true]'"
  })
  void hangsShuttersOutsideTheWindow(
      final String along,
      final String out,
      final int x,
      final int y,
      final int z,
      final String state) {
    final Template t = new Template("test", 6, 6, 6);
    CabinFrame.window(t, 3, 3, 2, along, "oak_trapdoor", out);
    assertEquals("minecraft:glass_pane", t.get(3, 3, 2));
    assertEquals("minecraft:glass_pane", t.get(3, 4, 2));
    assertEquals(state, t.get(x, y, z));
  }

  @Test
  void leavesShuttersOutWithoutATrapdoor() {
    final Template t = new Template("test", 6, 6, 6);
    CabinFrame.window(t, 3, 3, 2, "x", null, "north");
    assertEquals(2, t.cells().size());
    assertNull(t.get(2, 4, 1));
  }
}
