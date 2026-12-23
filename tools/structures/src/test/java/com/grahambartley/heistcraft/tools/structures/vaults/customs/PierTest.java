package com.grahambartley.heistcraft.tools.structures.vaults.customs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.structures.template.Template;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PierTest {

  @Test
  void standsOnPilingsWithADeckAbove() {
    final Template t = Pier.build("a");
    assertEquals("minecraft:spruce_log[axis=y]", t.get(1, 0, 0));
    assertEquals("minecraft:spruce_planks", t.get(5, Pier.DECK, 3));
  }

  @ParameterizedTest
  @ValueSource(strings = {"a", "b"})
  void aBoatLadderRunsFromTheDeckToTheFootOfThePilings(final String variant) {
    final Template t = Pier.build(variant);
    for (int y = 0; y <= Pier.DECK; y++) {
      assertEquals("minecraft:ladder[facing=north]", t.get(5, y, 0));
    }
    for (int y = 0; y < Pier.DECK; y++) {
      assertEquals("minecraft:spruce_log[axis=y]", t.get(5, y, 1));
    }
    assertEquals("minecraft:spruce_planks", t.get(5, Pier.DECK, 1));
    assertEquals("minecraft:air", t.get(5, Pier.DECK + 1, 0));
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
