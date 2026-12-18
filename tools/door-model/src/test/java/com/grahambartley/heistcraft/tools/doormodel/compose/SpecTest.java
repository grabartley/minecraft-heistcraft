package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpecTest {

  private static final Map<String, Object> SPEC =
      Recipes.of("{'part':'frame','material':'m','proud':0.3,'bead':{'width':1}}");
  private static final LeafSize SIZE = new LeafSize(1, 2);

  @Test
  void readsTextNumbersAndChildren() {
    assertEquals("m", Spec.text(SPEC, "material"));
    assertEquals("m", Spec.text(SPEC, "material", "other"));
    assertEquals("other", Spec.text(SPEC, "stileMaterial", "other"));
    assertEquals(0.3, Spec.number(SPEC, "proud", SIZE, 1));
    assertEquals(1, Spec.number(SPEC, "margin", SIZE, 1));
    assertEquals(Recipes.of("{'width':1}"), Spec.child(SPEC, "bead"));
    assertEquals(Map.of(), Spec.child(SPEC, "studs"));
  }

  @ParameterizedTest
  @CsvSource({"kind", "proud", "bead"})
  void namesThePartThatLacksAText(final String key) {
    final IllegalArgumentException thrown =
        assertThrows(IllegalArgumentException.class, () -> Spec.text(SPEC, key));
    assertEquals("A frame part needs " + key, thrown.getMessage());
  }

  @Test
  void readsAListOfNumberTuples() {
    final List<double[]> tuples = Spec.tuples(List.of(List.of(1, 2.5), List.of(3, 4)), 2, "pair");
    assertEquals(2, tuples.size());
    assertEquals(2.5, tuples.get(0)[1]);
    assertEquals(3, tuples.get(1)[0]);
  }

  @Test
  void refusesTuplesOfTheWrongShape() {
    assertThrows(IllegalArgumentException.class, () -> Spec.tuples(null, 2, "pair"));
    assertThrows(IllegalArgumentException.class, () -> Spec.tuples(List.of(List.of(1)), 2, "pair"));
    assertThrows(
        IllegalArgumentException.class, () -> Spec.tuples(List.of(List.of(1, "a")), 2, "pair"));
    assertThrows(IllegalArgumentException.class, () -> Spec.tuples(List.of(3), 2, "pair"));
  }
}
