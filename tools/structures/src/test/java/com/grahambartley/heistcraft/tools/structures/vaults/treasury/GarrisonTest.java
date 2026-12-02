package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GarrisonTest {

  private static Template garrison(final String variant) {
    final Template t = new Template("test", GatehouseGrid.W, GatehouseGrid.H, GatehouseGrid.D);
    Garrison.build(t, GatehouseGrid.DECK, variant);
    return t;
  }

  @ParameterizedTest
  @CsvSource({"a, 23", "b, 22"})
  void theVariantMovesTheAnvil(final String variant, final int x) {
    assertEquals("minecraft:anvil[facing=east]", garrison(variant).get(x, 15, 8));
  }

  @Test
  void hangsAKeyRackOverTheBenches() {
    final Template t = garrison("a");
    assertEquals("heistcraft:key_rack[facing=north]", t.get(18, 17, 10));
    assertEquals(
        "minecraft:polished_blackstone_stairs[facing=south,half=bottom]", t.get(13, 15, 10));
    assertEquals("minecraft:chain[axis=y]", t.get(18, TreasuryLayout.Y_TOP, 8));
  }
}
