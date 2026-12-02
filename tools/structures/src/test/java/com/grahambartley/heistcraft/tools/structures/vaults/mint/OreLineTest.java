package com.grahambartley.heistcraft.tools.structures.vaults.mint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OreLineTest {

  @ParameterizedTest
  @CsvSource({"a, 34", "b, 18"})
  void theRailTurnsSouthWhereTheVariantSays(final String variant, final int turn) {
    final Template t = new Template("x", 41, 17, 25);
    OreLine.build(t, variant);
    assertEquals("minecraft:rail[shape=south_west]", t.get(turn, 2, 12));
    assertEquals(2, t.entities().size());
  }

  @Test
  void aBinIsLogsRoundAHeapOfOre() {
    final Template t = new Template("x", 10, 5, 10);
    OreLine.bin(t, 1, 1, 4, 4, "gravel");
    assertEquals("minecraft:stripped_spruce_log[axis=x]", t.get(1, 2, 1));
    assertEquals("minecraft:gravel", t.get(2, 3, 2));
  }
}
