package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    assertEquals(
        Recipes.of("{'name':'b','from':[-0.3,4,5.5],'to':[3.3,30,6.5],'run':true}"), cubes.get(0));
    assertEquals(
        Recipes.of("{'name':'b','from':[-0.3,4,9.5],'to':[3.3,30,10.5],'run':true}"), cubes.get(1));
  }

  @Test
  void barsAcrossRunTheWidthOfTheBay() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of(
                "{'part':'bars','material':'b','direction':'across','count':1,'rows':'top',"
                    + "'proud':0.15}"),
            RAILED);
    assertEquals(
        List.of(Recipes.of("{'name':'b','from':[-0.15,25,2],'to':[3.15,26,14],'run':true}")),
        cubes);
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
        BarsPart.centres(
            Recipes.of("{'spacing':4}"), new LeafSize(1, 2), new Span(2, 14), 1, false));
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
            BarsPart.centres(
                Recipes.of("{'spacing':20}"), new LeafSize(1, 2), new Span(2, 14), 1, false));
  }

  @Test
  void refusesMoreBarsThanTheBayHasRoomFor() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            BarsPart.centres(
                Recipes.of("{'count':7}"), new LeafSize(1, 2), new Span(2, 14), 2, false));
  }

  @Test
  void capsCrownOnlyTheBarsThatReachTheTopOfTheLeaf() {
    final LeafLayout open =
        LeafLayout.of(
            Recipes.of("{'stile':2,'topRail':0,'bottomRail':2,'rails':{'at':[20],'thickness':2}}"),
            new LeafSize(1, 2));
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of("{'part':'bars','material':'b','count':2,'caps':{'material':'c','size':2}}"),
            open);
    final List<Map<String, Object>> caps = PartCubes.named(cubes, "c");
    assertEquals(2, caps.size());
    for (final Map<String, Object> cap : caps) {
      assertEquals(45, ((Number) ((List<?>) cap.get("rotation")).get(0)).doubleValue());
      assertEquals(29.58, PartCubes.from(cap, 1), 1e-9);
      assertEquals(31.58, PartCubes.to(cap, 1), 1e-9);
    }
  }

  @Test
  void teethPointDownFromTheFootOfEveryBarInTheBottomRow() {
    final LeafLayout open =
        LeafLayout.of(
            Recipes.of("{'stile':0,'topRail':0,'bottomRail':2,'rails':{'at':[20],'thickness':2}}"),
            new LeafSize(1, 2));
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of(
                "{'part':'bars','material':'b','count':3,'teeth':{'material':'t','size':2}}"),
            open);
    final List<Map<String, Object>> teeth = PartCubes.named(cubes, "t");
    assertEquals(3, teeth.size());
    for (final Map<String, Object> tooth : teeth) {
      assertEquals(45, ((Number) ((List<?>) tooth.get("rotation")).get(0)).doubleValue());
      assertEquals(1, PartCubes.from(tooth, 1), 1e-9);
      assertEquals(3, PartCubes.to(tooth, 1), 1e-9);
    }
  }

  @Test
  void refusesAToothThatWouldHangBelowTheLeaf() {
    final LeafLayout open =
        LeafLayout.of(Recipes.of("{'stile':0,'topRail':0,'bottomRail':1}"), new LeafSize(1, 2));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of(
                    "{'part':'bars','material':'b','count':1,'teeth':{'material':'t','size':2}}"),
                open));
  }

  @Test
  void barsOnTheSizeALeafGrowsFromRepeatEveryCellSoAGrownCellTiles() {
    final List<Double> centres =
        BarsPart.centres(
            Recipes.of("{'spacing':5}"),
            new LeafSize(LeafSize.WIDEST, 2),
            new Span(2, 78),
            1,
            true);
    assertEquals(BarsPart.tiling(new Span(2, 78), 1, 5), centres);
    assertEquals(13, centres.size());
    assertEquals(40, (centres.get(0) + centres.get(centres.size() - 1)) / 2);
    for (final double centre : centres) {
      if (centre + LeafSize.CELL <= centres.get(centres.size() - 1)) {
        assertTrue(centres.contains(centre + LeafSize.CELL), centre + " in " + centres);
      }
    }
  }

  @Test
  void refusesATilingPitchWiderThanTheSpan() {
    assertThrows(IllegalArgumentException.class, () -> BarsPart.tiling(new Span(0, 2), 1, 16));
  }
}
