package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PierTest {

  @Test
  void standsOnPilingsWithADeckAbove() {
    final Template t = Pier.build("a");
    assertEquals("minecraft:spruce_log[axis=y]", t.get(1, 0, 0));
    assertEquals("minecraft:spruce_planks", t.get(5, Pier.DECK, 3));
  }

  @Test
  void drownedGuardTheUndersideOfTheDeck() {
    assertEquals(
        3,
        Pier.build("b").fixtures().stream().filter(f -> f.kind().equals("drowned_post")).count());
  }

  @ParameterizedTest
  @CsvSource({"a, 2, 3, minecraft:barrel", "b, 6, 10, minecraft:barrel"})
  void stacksCargoByVariant(final String variant, final int x, final int z, final String cargo) {
    assertEquals(cargo, Pier.build(variant).get(x, Pier.DECK + 1, z));
  }
}
