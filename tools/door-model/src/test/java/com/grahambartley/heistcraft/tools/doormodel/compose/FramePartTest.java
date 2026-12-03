package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class FramePartTest {

  private final FramePart part = new FramePart();

  @Test
  void drawsTwoStilesAndTheRailsBetweenThem() {
    assertEquals(
        List.of(
            Recipes.of("{'name':'s','from':[-0.3,0,0],'to':[3.3,32,2]}"),
            Recipes.of("{'name':'s','from':[-0.3,0,14],'to':[3.3,32,16]}"),
            Recipes.of("{'name':'r','from':[-0.3,0,2],'to':[3.3,4,14]}"),
            Recipes.of("{'name':'r','from':[-0.3,30,2],'to':[3.3,32,14]}")),
        part.cubes(
            Recipes.of("{'part':'frame','material':'r','stileMaterial':'s'}"),
            Recipes.framed(1, 2)));
  }

  @Test
  void aLeafWithNoFrameInItsLayoutGetsNone() {
    assertEquals(
        List.of(), part.cubes(Recipes.of("{'part':'frame','material':'r'}"), Recipes.plain(1, 2)));
  }
}
