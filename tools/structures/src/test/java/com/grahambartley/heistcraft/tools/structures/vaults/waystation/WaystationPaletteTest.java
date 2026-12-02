package com.grahambartley.heistcraft.tools.structures.vaults.waystation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WaystationPaletteTest {

  @Test
  void listsBiomesInGenerationOrder() {
    assertEquals(
        List.of("plains", "taiga", "meadow"), List.copyOf(WaystationPalette.BIOMES.keySet()));
  }

  @ParameterizedTest
  @CsvSource({
    "plains, oak, oak_planks, cobblestone, coarse_dirt",
    "taiga, spruce, spruce_planks, mossy_cobblestone, podzol",
    "meadow, birch, birch_planks, stone_bricks, coarse_dirt"
  })
  void picksEachBiomesMaterials(
      final String biome,
      final String wood,
      final String planks,
      final String base,
      final String yard) {
    final WaystationPalette palette = WaystationPalette.BIOMES.get(biome);
    assertEquals(wood, palette.wood());
    assertEquals(planks, palette.planks());
    assertEquals(base, palette.base());
    assertEquals(yard, palette.yard());
  }
}
