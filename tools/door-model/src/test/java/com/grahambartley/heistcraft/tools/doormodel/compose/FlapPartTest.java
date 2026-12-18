package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FlapPartTest {

  private final FlapPart part = new FlapPart();

  private List<Map<String, Object>> flap(final Object column, final int width) {
    return part.cubes(
        Recipes.of("{'part':'flap','material':'f','border':2,'column':" + column + "}"),
        Recipes.framed(width, 2));
  }

  @ParameterizedTest
  @CsvSource({"0, 1", "1, 3", "2, 4"})
  void cutsTheOpeningAtTheFootOfItsColumn(final int column, final int width) {
    final Map<String, Object> hole = flap(column, width).get(0);
    assertEquals(Carving.HOLE, hole.get("name"));
    assertEquals(column * 16 + 5.0, PartCubes.from(hole, 2));
    assertEquals(column * 16 + 11.0, PartCubes.to(hole, 2));
    assertEquals(0.0, PartCubes.from(hole, 1));
    assertEquals(7.0, PartCubes.to(hole, 1));
  }

  @Test
  void linesTheOpeningWithTwoJambsAndALintelThroughTheLeaf() {
    final List<Map<String, Object>> lining = PartCubes.named(flap(0, 1), "f");
    assertEquals(3, lining.size());
    for (final Map<String, Object> cube : lining) {
      assertTrue(PartCubes.from(cube, 0) < Cubes.FRONT && PartCubes.to(cube, 0) > Cubes.BACK);
    }
    assertEquals(List.of(3.0, 11.0, 3.0), lining.stream().map(c -> PartCubes.from(c, 2)).toList());
    assertEquals(List.of(5.0, 13.0, 13.0), lining.stream().map(c -> PartCubes.to(c, 2)).toList());
    assertEquals(9.0, PartCubes.to(lining.get(2), 1));
  }

  @Test
  void cutsTheFrameAndSlabButNotItsOwnLining() {
    final List<Map<String, Object>> cubes =
        LeafComposer.flapped(
            Recipes.of(
                "{'layout':{'stile':2,'topRail':2,'bottomRail':3},'parts':["
                    + "{'part':'slab','material':'s','within':'frame'},"
                    + "{'part':'frame','material':'r'}],"
                    + "'flap':[{'part':'flap','material':'f'}]}"),
            new LeafSize(1, 2),
            0);
    for (final Map<String, Object> cube : cubes) {
      assertFalse(
          PartCubes.from(cube, 1) < 7 && PartCubes.to(cube, 2) > 5 && PartCubes.from(cube, 2) < 11,
          cube.toString());
    }
    assertEquals(3, PartCubes.named(cubes, "f").size());
    assertTrue(PartCubes.named(cubes, "r").size() > 4, "the bottom rail is cut in two");
  }

  @ParameterizedTest
  @CsvSource({"-1", "1", "0.5"})
  void refusesAColumnOutsideTheLeaf(final String column) {
    assertThrows(IllegalArgumentException.class, () -> flap(column, 1));
  }

  @Test
  void needsAColumn() {
    assertThrows(
        IllegalArgumentException.class,
        () -> part.cubes(Recipes.of("{'part':'flap','material':'f'}"), Recipes.framed(1, 2)));
  }
}
