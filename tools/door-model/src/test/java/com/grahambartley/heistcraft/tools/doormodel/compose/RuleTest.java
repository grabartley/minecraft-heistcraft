package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RuleTest {

  private static Object by(final String by) {
    return Recipes.of("{'by':'" + by + "','values':[10,20,30,40,50]}");
  }

  @ParameterizedTest
  @CsvSource({
    "width, 3, 5, 30",
    "height, 3, 5, 50",
    "min, 3, 5, 30",
    "max, 3, 5, 50",
    "scale, 1, 5, 20",
    "scale, 2, 5, 30",
    "scale, 5, 3, 30",
    "scale, 5, 5, 50"
  })
  void picksTheValueForTheLeaf(
      final String by, final int width, final int height, final double expected) {
    assertEquals(expected, Rule.number(by(by), new LeafSize(width, height), 0));
  }

  @Test
  void aPlainNumberIsTheSameAtEverySize() {
    assertEquals(2.5, Rule.number(2.5, new LeafSize(1, 2), 0));
    assertEquals(2.5, Rule.number(2.5, new LeafSize(5, 5), 0));
  }

  @Test
  void aMissingValueFallsBack() {
    assertEquals(7, Rule.number(null, new LeafSize(1, 2), 7));
    assertEquals(List.of(), Rule.numbers(null, new LeafSize(1, 2)));
  }

  @Test
  void readsAListForTheLeaf() {
    final Object lists = Recipes.of("{'by':'height','values':[[],[6,-6],[7],[8],[9]]}");
    assertEquals(List.of(6.0, -6.0), Rule.numbers(lists, new LeafSize(1, 2)));
    assertEquals(List.of(3.0), Rule.numbers(3, new LeafSize(1, 2)));
  }

  @Test
  void refusesARuleItCannotRead() {
    final LeafSize size = new LeafSize(3, 3);
    assertThrows(IllegalArgumentException.class, () -> Rule.number(by("depth"), size, 0));
    assertThrows(
        IllegalArgumentException.class,
        () -> Rule.number(Recipes.of("{'by':'width','values':[1,2]}"), size, 0));
    assertThrows(IllegalArgumentException.class, () -> Rule.number("wide", size, 0));
    assertThrows(
        IllegalArgumentException.class,
        () -> Rule.number(Recipes.of("{'by':3,'values':[1,2,3,4,5]}"), size, 0));
    assertThrows(IllegalArgumentException.class, () -> Rule.numbers("wide", size));
  }
}
