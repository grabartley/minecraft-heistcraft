package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CreepPartTest {

  private final CreepPart part = new CreepPart();

  private List<Map<String, Object>> creep(final int width) {
    return part.cubes(
        Recipes.of(
            "{'part':'creep','material':'c','height':10,'proud':0.4,"
                + "'edge':[[3,1],[2,0.5],[4,0.05]]}"),
        Recipes.framed(width, 2));
  }

  @Test
  void stepsAlongTheFootRisingToEachShareOfTheHeight() {
    final List<Map<String, Object>> cubes = creep(1);
    assertEquals(
        Recipes.of("{'name':'c','from':[-0.4,0,0],'to':[3.4,10,3],'run':true}"), cubes.get(0));
    assertEquals(
        Recipes.of("{'name':'c','from':[-0.4,0,3],'to':[3.4,5,5],'run':true}"), cubes.get(1));
    assertEquals(1, PartCubes.to(cubes.get(2), 1), "every step is at least a pixel high");
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 3, 5})
  void theEdgeRepeatsToFillTheWholeLeafAndStopsAtItsEdge(final int width) {
    final List<Map<String, Object>> cubes = creep(width);
    double along = 0;
    for (final Map<String, Object> cube : cubes) {
      assertEquals(along, PartCubes.from(cube, 2));
      along = PartCubes.to(cube, 2);
    }
    assertEquals(width * 16.0, along);
  }

  @Test
  void refusesAMissingOrBadEdge() {
    assertThrows(IllegalArgumentException.class, () -> CreepPart.edge(null));
    assertThrows(IllegalArgumentException.class, () -> CreepPart.edge(List.of()));
    assertThrows(IllegalArgumentException.class, () -> CreepPart.edge(List.of(List.of(0, 1))));
    assertThrows(IllegalArgumentException.class, () -> CreepPart.edge(List.of(List.of(2))));
    assertThrows(IllegalArgumentException.class, () -> CreepPart.edge(List.of(List.of(2, 1.5))));
    assertThrows(IllegalArgumentException.class, () -> CreepPart.edge(List.of(List.of(2, -0.1))));
  }
}
