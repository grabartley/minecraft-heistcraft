package com.grahambartley.heistcraft.tools.doormodel.materials;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorMaterialsTest {

  @ParameterizedTest
  @CsvSource({
    "barn_door, top, only, minecraft:block/mangrove_planks",
    "sandstone_door, bottom, first, minecraft:block/sandstone_top",
    "wrought_iron_door, middle, last, minecraft:block/anvil",
    "oak_vault_door, middle, inner, heistcraft:block/oak_vault_door_middle_inner",
    "unknown, bottom, only, heistcraft:block/unknown_bottom_only"
  })
  void panelTextureUsesTheVanillaPanelOrTheStylesOwnCellTexture(
      final String style, final String seg, final String col, final String expected) {
    assertEquals(expected, DoorMaterials.panelTexture(style, seg, col));
  }

  @Test
  void tablesHoldThePythonEntries() {
    assertEquals(31, DoorMaterials.PANELS.size());
    assertEquals(31, DoorMaterials.BORDERED.size());
    assertEquals(
        Set.of(
            "barn_door", "dutch_door", "keep_door", "pet_door", "porthole_door", "windowed_door"),
        DoorMaterials.TURNED);
  }

  @Test
  void dyesAreTheSixteenInVanillaOrder() {
    assertEquals(16, DoorMaterials.DYES.size());
    assertEquals("white", DoorMaterials.DYES.get(0));
    assertEquals("light_gray", DoorMaterials.DYES.get(8));
    assertEquals("black", DoorMaterials.DYES.get(15));
  }

  @Test
  void borderedHoldsTheNamedTilesAndEveryStainedGlass() {
    assertEquals(
        "minecraft:block/black_stained_glass", new TreeSet<>(DoorMaterials.BORDERED).first());
    assertTrue(DoorMaterials.BORDERED.contains("minecraft:block/glass"));
    assertTrue(DoorMaterials.BORDERED.contains("minecraft:block/quartz_block_side"));
    assertTrue(DoorMaterials.BORDERED.contains("minecraft:block/weathered_copper"));
    for (final String dye : DoorMaterials.DYES) {
      assertTrue(DoorMaterials.BORDERED.contains("minecraft:block/" + dye + "_stained_glass"));
    }
  }

  @Test
  void glintNamesDrawOnlyTheBroadFaces() {
    assertEquals("@v:block/glass[2,2,5,5]^", DoorMaterials.GLINT_LONG);
    assertEquals("@v:block/glass[12,12,14,14]^", DoorMaterials.GLINT_SHORT);
  }
}
