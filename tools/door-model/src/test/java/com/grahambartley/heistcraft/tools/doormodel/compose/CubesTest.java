package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CubesTest {

  private static final Span UP = new Span(2, 6);
  private static final Span ALONG = new Span(1, 5);

  @Test
  void buildsACubeInLeafSpace() {
    assertEquals(
        Recipes.of("{'name':'@iron.bevel','from':[0,2,1],'to':[3,6,5]}"),
        Cubes.cube("@iron.bevel", new Span(0, 3), UP, ALONG));
  }

  @ParameterizedTest
  @CsvSource({"0.3, -0.3, 3.3", "0, 0, 3", "0.45, -0.45, 3.45"})
  void aThroughCubeStandsProudOfBothFaces(
      final double proud, final double front, final double back) {
    final Map<String, Object> cube = Cubes.through("m", proud, UP, ALONG);
    assertEquals(front, PartCubes.from(cube, 0));
    assertEquals(back, PartCubes.to(cube, 0));
    assertEquals(2.0, PartCubes.from(cube, 1));
    assertEquals(5.0, PartCubes.to(cube, 2));
  }

  @Test
  void aThroughCubeOnARaisedPartStandsProudOfItOnBothFaces() {
    final Map<String, Object> cube = Cubes.through("m", 0.3, 0.2, UP, ALONG);
    assertEquals(-0.5, PartCubes.from(cube, 0));
    assertEquals(3.5, PartCubes.to(cube, 0));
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

  @Test
  void aCarvedCubeIsMarkedForCarving() {
    final Map<String, Object> cube = Cubes.carved(Cubes.through("m", 0, UP, ALONG));
    assertEquals(true, cube.get(Carving.CARVED));
  }

  @Test
  void aHoleRunsRightThroughTheLeaf() {
    final Map<String, Object> hole = Cubes.hole(UP, ALONG);
    assertEquals(Carving.HOLE, hole.get("name"));
    assertEquals(Cubes.FRONT, PartCubes.from(hole, 0));
    assertEquals(Cubes.BACK, PartCubes.to(hole, 0));
  }

  @Test
  void movesACubeAndItsTurningPointAcrossTheCell() {
    final Map<String, Object> cube =
        Cubes.across(Cubes.turned(Cubes.through("m", 0, UP, ALONG), 45), 6.5);
    assertEquals(Recipes.of("{'p':[6.5,2,1]}").get("p"), cube.get("from"));
    assertEquals(Recipes.of("{'p':[9.5,6,5]}").get("p"), cube.get("to"));
    assertEquals(Recipes.of("{'p':[8,4,3]}").get("p"), cube.get("origin"));
    assertEquals(Recipes.of("{'r':[45,0,0]}").get("r"), cube.get("rotation"));
  }
}
