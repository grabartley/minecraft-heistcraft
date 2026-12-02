package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CustomsPaletteTest {

  @Test
  void hasATemperateAndAColdGroupInOrder() {
    assertEquals(List.of("temperate", "cold"), List.copyOf(CustomsPalette.GROUPS.keySet()));
  }

  @ParameterizedTest
  @CsvSource({"temperate, oak", "cold, spruce"})
  void namesTheWoodFromItsSlab(final String group, final String wood) {
    assertEquals(wood, CustomsPalette.GROUPS.get(group).woodName());
  }
}
