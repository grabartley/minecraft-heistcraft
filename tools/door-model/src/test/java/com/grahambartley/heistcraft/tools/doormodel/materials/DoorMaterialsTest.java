package com.grahambartley.heistcraft.tools.doormodel.materials;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class DoorMaterialsTest {

  @Test
  void borderedHoldsThirtyOneTiles() {
    assertEquals(31, DoorMaterials.BORDERED.size());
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
