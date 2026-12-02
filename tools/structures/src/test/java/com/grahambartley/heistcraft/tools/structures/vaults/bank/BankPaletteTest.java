package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BankPaletteTest {

  @Test
  void hasThreeBiomesInOrder() {
    assertEquals(List.of("plains", "desert", "savanna"), List.copyOf(BankPalette.BIOMES.keySet()));
  }

  @ParameterizedTest
  @CsvSource({"plains, spruce, dark_oak_door", "desert, birch, acacia_door"})
  void eachBiomeHasItsStaffWoodAndDoor(final String biome, final String staff, final String door) {
    assertEquals(staff, BankPalette.BIOMES.get(biome).staff());
    assertEquals(door, BankPalette.BIOMES.get(biome).door());
  }
}
