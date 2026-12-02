package com.grahambartley.heistcraft.tools.structures.vaults.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CisternTest {

  @ParameterizedTest
  @CsvSource({"a, minecraft:prismarine_bricks", "b, minecraft:dark_prismarine"})
  void isFloodedAroundItsPillars(final String variant, final String pillar) {
    final Template t = Cistern.build(variant);
    assertEquals("minecraft:water", t.get(2, 3, 2));
    assertEquals(pillar, t.get(5, 3, 5));
  }
}
