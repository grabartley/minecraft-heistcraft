package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class RailsPartTest {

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
