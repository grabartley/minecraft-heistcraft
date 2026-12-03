package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CubesTest {

  private static final Span UP = new Span(2, 6);
  private static final Span ALONG = new Span(1, 5);

  @Test
  void buildsACubeInLeafSpace() {
    assertEquals(
        Recipes.of("{'name':'@iron.bevel','from':[0,2,1],'to':[3,6,5]}"),
        Cubes.cube("@iron.bevel", new Span(0, 3), UP, ALONG));
  }

  @Test
  void aThroughCubeStandsProudOfBothFaces() {
    assertEquals(
        Recipes.of("{'name':'m','from':[-0.3,2,1],'to':[3.3,6,5]}"),
        Cubes.through("m", 0.3, UP, ALONG));
  }

  @Test
  void aPartOnBothFacesSitsOnWhatItRestsOn() {
    assertEquals(
        List.of(
            Recipes.of("{'name':'m','from':[-0.5,2,1],'to':[-0.3,6,5]}"),
            Recipes.of("{'name':'m','from':[3.3,2,1],'to':[3.5,6,5]}")),
        Cubes.bothFaces("m", 0.3, 0.2, UP, ALONG));
  }

  @Test
  void keepsOnlyTheNamedFaces() {
    final Map<String, Object> cube =
        Cubes.keeping(Cubes.through("m", 0, UP, ALONG), List.of("west", "east"));
    assertEquals(List.of("west", "east"), cube.get("keep"));
  }

  @Test
  void turnsACubeAboutItsOwnCentre() {
    final Map<String, Object> cube = Cubes.turned(Cubes.through("m", 0, UP, ALONG), 45);
    assertEquals(Recipes.of("{'o':[1.5,4,3]}").get("o"), cube.get("origin"));
    assertEquals(Recipes.of("{'r':[45,0,0]}").get("r"), cube.get("rotation"));
  }
}
