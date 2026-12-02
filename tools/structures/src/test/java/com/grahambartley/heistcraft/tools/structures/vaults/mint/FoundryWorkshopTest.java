package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FoundryWorkshopTest {

  private final Template t = new Template("x", 41, 17, 25);

  @Test
  void aCrucibleHoldsLavaOverMagma() {
    FoundryWorkshop.crucible(t, 13, 16);
    assertEquals("minecraft:magma_block", t.get(14, 3, 17));
    assertEquals("minecraft:lava_cauldron", t.get(14, 4, 17));
    assertEquals("minecraft:iron_bars", t.get(15, 4, 18));
  }

  @Test
  void aMouldBenchSkipsEveryThirdCell() {
    FoundryWorkshop.mouldBench(t, 14, 19, 3, "south");
    assertEquals("minecraft:iron_trapdoor[facing=south,half=bottom,open=false]", t.get(14, 3, 3));
    assertEquals(null, t.get(15, 3, 3));
  }

  @ParameterizedTest
  @CsvSource({"a, 25", "b, 24"})
  void stacksCoalByVariant(final String variant, final int x) {
    FoundryWorkshop.fuelStore(t, variant);
    assertEquals("minecraft:coal_block", t.get(x, 3, 2));
    assertEquals("minecraft:barrel", t.get(24, 2, 3));
  }

  @Test
  void theAssayBenchHasItsNotes() {
    FoundryWorkshop.assayBench(t);
    FoundryWorkshop.castingTable(t);
    assertTrue(t.loreKeys().contains("book.heistcraft.lore.mint.assay.title"));
    assertEquals("minecraft:anvil[facing=north]", t.get(26, 3, 18));
  }
}
