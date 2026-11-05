package com.grahambartley.moredoors.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CoalCellarTest {

  @ParameterizedTest
  @CsvSource({"a, minecraft:air", "b, minecraft:coal_block"})
  void variantBKeepsASpareBlockOfCoal(final String variant, final String block) {
    assertEquals(block, CoalCellar.build(variant).get(2, 3, 1));
  }

  @Test
  void linksTheLevelToTheRamp() {
    assertEquals("more-doors:vault/bank/coal_ramp", CoalCellar.build("a").jigsaws().get(1).pool());
  }
}
