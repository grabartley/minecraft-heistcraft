package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RailsPartTest {

  @ParameterizedTest
  @CsvSource({"0, 0, 0", "1, 0, 1", "2, 1, 5", "1, 2, 5", "0, 2, 2"})
  void drawsOneCubePerRailAndOnePerMullionInEachRow(
      final int rails, final int mullions, final int cubes) {
    final LeafLayout layout =
        LeafLayout.of(
            Recipes.of(
                "{'stile':2,'rails':{'count':"
                    + rails
                    + ",'thickness':2},'mullions':{'count':"
                    + mullions
                    + ",'thickness':2}}"),
            new LeafSize(4, 4));
    assertEquals(
        cubes, new RailsPart().cubes(Recipes.of("{'part':'rails','material':'r'}"), layout).size());
  }

  @Test
  void railsRunAcrossAndMullionsStopAtEachRail() {
    final LeafLayout layout =
        LeafLayout.of(
            Recipes.of(
                "{'stile':2,'topRail':2,'bottomRail':2,'rails':{'at':[16],'thickness':2},"
                    + "'mullions':{'at':[16],'thickness':2}}"),
            new LeafSize(2, 2));
    assertEquals(
        List.of(
            Recipes.of("{'name':'r','from':[-0.2,15,2],'to':[3.2,17,30]}"),
            Recipes.of("{'name':'m','from':[-0.2,2,15],'to':[3.2,15,17]}"),
            Recipes.of("{'name':'m','from':[-0.2,17,15],'to':[3.2,30,17]}")),
        new RailsPart()
            .cubes(
                Recipes.of("{'part':'rails','material':'r','mullionMaterial':'m','proud':0.2}"),
                layout));
  }
}
