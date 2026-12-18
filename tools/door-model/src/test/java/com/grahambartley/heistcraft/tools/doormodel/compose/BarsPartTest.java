package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BarsPartTest {

  private final BarsPart part = new BarsPart();

  private static final LeafLayout RAILED =
      LeafLayout.of(
          Recipes.of("{'stile':2,'topRail':2,'bottomRail':2,'rails':{'at':[20],'thickness':2}}"),
          new LeafSize(1, 2));

  @Test
  void spreadsUprightBarsEvenlyAcrossEachBay() {
    final List<Map<String, Object>> cubes =
        part.cubes(Recipes.of("{'part':'bars','material':'b','count':2}"), Recipes.framed(1, 2));
    assertEquals(2, cubes.size());
    assertEquals(Recipes.of("{'name':'b','from':[-0.3,4,5.5],'to':[3.3,30,6.5]}"), cubes.get(0));
    assertEquals(Recipes.of("{'name':'b','from':[-0.3,4,9.5],'to':[3.3,30,10.5]}"), cubes.get(1));
  }

  @Test
  void barsAcrossRunTheWidthOfTheBay() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of(
                "{'part':'bars','material':'b','direction':'across','count':1,'rows':'top',"
                    + "'proud':0.15}"),
            RAILED);
    assertEquals(List.of(Recipes.of("{'name':'b','from':[-0.15,25,2],'to':[3.15,26,14]}")), cubes);
  }

  @Test
  void drawsOnlyInTheRowsItNames() {
    final List<Map<String, Object>> cubes =
        part.cubes(Recipes.of("{'part':'bars','material':'b','rows':'lower'}"), RAILED);
    assertEquals(1, cubes.size());
    assertEquals(2, PartCubes.from(cubes.get(0), 1));
    assertEquals(19, PartCubes.to(cubes.get(0), 1));
  }

  @Test
  void aDepthPutsTheBarsInsideTheLeaf() {
    final Map<String, Object> bar =
        part.cubes(Recipes.of("{'part':'bars','material':'b','depth':[1,2]}"), Recipes.framed(1, 2))
            .get(0);
    assertEquals(1, PartCubes.from(bar, 0));
    assertEquals(2, PartCubes.to(bar, 0));
  }

  @Test
  void spacingSetsHowManyBarsFit() {
    assertEquals(
        List.of(6.0, 10.0),
        BarsPart.centres(Recipes.of("{'spacing':4}"), new LeafSize(1, 2), new Span(2, 14), 1));
  }

  @Test
  void refusesADirectionItDoesNotKnow() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of("{'part':'bars','material':'b','direction':'sideways'}"),
                Recipes.framed(1, 2)));
  }

  @Test
  void refusesASpacingThatLeavesNoRoomForABar() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BarsPart.centres(Recipes.of("{'spacing':20}"), new LeafSize(1, 2), new Span(2, 14), 1));
  }

  @Test
  void refusesMoreBarsThanTheBayHasRoomFor() {
    assertThrows(
        IllegalArgumentException.class,
        () -> BarsPart.centres(Recipes.of("{'count':7}"), new LeafSize(1, 2), new Span(2, 14), 2));
  }
}
