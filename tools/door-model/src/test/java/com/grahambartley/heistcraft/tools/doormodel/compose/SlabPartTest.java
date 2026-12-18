package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SlabPartTest {

  private final SlabPart part = new SlabPart();

  @Test
  void fillsTheWholeLeafByDefault() {
    assertEquals(
        List.of(Recipes.of("{'name':'m','from':[0,0,0],'to':[3,32,16],'carved':true}")),
        part.cubes(Recipes.of("{'part':'slab','material':'m'}"), Recipes.plain(1, 2)));
  }

  @Test
  void aSlabInsideAFrameTucksUnderItAndKeepsItsBroadFaces() {
    assertEquals(
        List.of(
            Recipes.of(
                "{'name':'m','from':[1,3.5,1.5],'to':[2,30.5,14.5],'keep':['west','east'],"
                    + "'carved':true}")),
        part.cubes(
            Recipes.of("{'part':'slab','material':'m','depth':[1,2],'within':'frame'}"),
            Recipes.framed(1, 2)));
  }

  @Test
  void aSlabFillsOnlyTheRowsItNamesAndTucksUnderTheRailBetween() {
    final LeafLayout layout =
        LeafLayout.of(
            Recipes.of("{'stile':2,'topRail':2,'bottomRail':2,'rails':{'at':[20],'thickness':2}}"),
            new LeafSize(1, 2));
    final Map<String, Object> top =
        part.cubes(
                Recipes.of("{'part':'slab','material':'m','within':'frame','rows':'top'}"), layout)
            .get(0);
    final Map<String, Object> lower =
        part.cubes(
                Recipes.of("{'part':'slab','material':'m','within':'frame','rows':'lower'}"),
                layout)
            .get(0);
    assertEquals(20.5, PartCubes.from(top, 1));
    assertEquals(30.5, PartCubes.to(top, 1));
    assertEquals(1.5, PartCubes.from(lower, 1));
    assertEquals(19.5, PartCubes.to(lower, 1));
  }

  @ParameterizedTest
  @CsvSource({"0, 32, 0, 32", "2, 30, 1.5, 30.5", "0, 28, 0, 28.5", "4, 32, 3.5, 32"})
  void aSlabTucksUnderAFrameAndStopsAtTheLeafEdge(
      final double from, final double to, final double tuckedFrom, final double tuckedTo) {
    assertEquals(new Span(tuckedFrom, tuckedTo), SlabPart.tucked(new Span(from, to), 32));
  }

  @Test
  void refusesRowsOutsideAFrame() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of("{'part':'slab','material':'m','rows':'top'}"), Recipes.plain(1, 2)));
  }
}
