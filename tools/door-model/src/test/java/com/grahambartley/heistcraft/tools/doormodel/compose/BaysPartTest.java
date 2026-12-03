package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BaysPartTest {

  private final BaysPart part = new BaysPart();

  @Test
  void raisesAPanelInsideEachBay() {
    assertEquals(
        List.of(Recipes.of("{'name':'m','from':[-0.3,6,4],'to':[3.3,28,12]}")),
        part.cubes(Recipes.of("{'part':'bays','material':'m','margin':2}"), Recipes.framed(1, 2)));
  }

  @ParameterizedTest
  @CsvSource({"all, 3", "top, 1", "bottom, 1", "upper, 2", "lower, 2"})
  void drawsOnlyTheRowsItIsAskedFor(final String rows, final int panels) {
    final LeafLayout tiers =
        LeafLayout.of(Recipes.of("{'rails':{'count':2,'thickness':2}}"), new LeafSize(1, 3));
    assertEquals(
        panels,
        part.cubes(
                Recipes.of("{'part':'bays','material':'m','margin':1,'rows':'" + rows + "'}"),
                tiers)
            .size());
  }

  @Test
  void aBeadIsARingRoundThePanel() {
    assertEquals(
        List.of(
            Recipes.of("{'name':'b','from':[-0.2,6,4],'to':[3.2,7,12]}"),
            Recipes.of("{'name':'b','from':[-0.2,27,4],'to':[3.2,28,12]}"),
            Recipes.of("{'name':'b','from':[-0.2,7,4],'to':[3.2,27,5]}"),
            Recipes.of("{'name':'b','from':[-0.2,7,11],'to':[3.2,27,12]}")),
        part.cubes(
            Recipes.of("{'part':'bays','margin':2,'bead':{'material':'b','width':1,'proud':0.2}}"),
            Recipes.framed(1, 2)));
  }

  @Test
  void skipsABayTooSmallToHoldAPanelAndRowsItWasNotAskedFor() {
    assertEquals(
        List.of(),
        part.cubes(Recipes.of("{'part':'bays','material':'m','margin':5}"), Recipes.framed(1, 2)));
    final LeafLayout tiers =
        LeafLayout.of(Recipes.of("{'rails':{'at':[16],'thickness':2}}"), new LeafSize(1, 2));
    assertEquals(
        List.of(Recipes.of("{'name':'m','from':[-0.3,19,2],'to':[3.3,30,14]}")),
        part.cubes(Recipes.of("{'part':'bays','material':'m','margin':2,'rows':'top'}"), tiers));
  }
}
