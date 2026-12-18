package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FramePartTest {

  private final FramePart part = new FramePart();

  @Test
  void drawsTwoStilesAndTheRailsBetweenThem() {
    assertEquals(
        List.of(
            Recipes.of("{'name':'s','from':[-0.3,0,0],'to':[3.3,32,2],'carved':true}"),
            Recipes.of("{'name':'s','from':[-0.3,0,14],'to':[3.3,32,16],'carved':true}"),
            Recipes.of("{'name':'r','from':[-0.3,0,2],'to':[3.3,4,14],'carved':true}"),
            Recipes.of("{'name':'r','from':[-0.3,30,2],'to':[3.3,32,14],'carved':true}")),
        part.cubes(
            Recipes.of("{'part':'frame','material':'r','stileMaterial':'s'}"),
            Recipes.framed(1, 2)));
  }

  @ParameterizedTest
  @CsvSource({"1, 2", "3, 4", "5, 5"})
  void theFrameRunsRoundTheWholeLeafAtEverySize(final int width, final int height) {
    final List<Map<String, Object>> cubes =
        part.cubes(Recipes.of("{'part':'frame','material':'r'}"), Recipes.framed(width, height));
    assertEquals(4, cubes.size());
    assertEquals(height * 16.0, PartCubes.to(cubes.get(0), 1));
    assertEquals(width * 16.0, PartCubes.to(cubes.get(1), 2));
    assertEquals(width * 16.0 - 2, PartCubes.to(cubes.get(3), 2));
    assertEquals(height * 16.0, PartCubes.to(cubes.get(3), 1));
  }

  @Test
  void aLeafWithNoFrameInItsLayoutGetsNone() {
    assertEquals(
        List.of(), part.cubes(Recipes.of("{'part':'frame','material':'r'}"), Recipes.plain(1, 2)));
  }

  @Test
  void studsRunRoundTheMiddleOfTheFrameOnBothFaces() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of(
                "{'part':'frame','material':'r','proud':0.3,"
                    + "'studs':{'material':'n','size':1,'spacing':6,'proud':0.2}}"),
            Recipes.framed(1, 2));
    final List<Map<String, Object>> studs = PartCubes.named(cubes, "n");
    assertEquals(0, studs.size() % 2);
    for (final Map<String, Object> stud : studs) {
      final double up = (PartCubes.from(stud, 1) + PartCubes.to(stud, 1)) / 2;
      final double along = (PartCubes.from(stud, 2) + PartCubes.to(stud, 2)) / 2;
      final boolean onStile = along == 1 || along == 15;
      final boolean onRail = up == 2 || up == 31;
      assertTrue(onStile || onRail, "a stud sits on the frame: " + stud);
      final boolean front = PartCubes.to(stud, 0) == -0.3;
      final boolean back = PartCubes.from(stud, 0) == 3.3;
      assertTrue(front || back, "a stud sits on the frame's face: " + stud);
    }
    assertEquals(
        studs.size() / 2, studs.stream().filter(stud -> PartCubes.to(stud, 0) == -0.3).count());
  }

  @Test
  void studsAreSpreadEvenlyFromEndToEnd() {
    assertEquals(List.of(2.0, 8.0, 14.0), FramePart.spread(new Span(2, 14), 6));
    assertEquals(List.of(2.0, 14.0), FramePart.spread(new Span(2, 14), 20));
  }

  @Test
  void studsSitAtTheseExactPlacesOnAOneByTwoLeafWithEachCornerOnce() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of(
                "{'part':'frame','material':'r','proud':0.3,"
                    + "'studs':{'material':'n','size':1,'spacing':6,'proud':0.2}}"),
            Recipes.framed(1, 2));
    final List<List<Double>> front =
        PartCubes.named(cubes, "n").stream()
            .filter(stud -> PartCubes.to(stud, 0) == -0.3)
            .map(
                stud ->
                    List.of(
                        (PartCubes.from(stud, 1) + PartCubes.to(stud, 1)) / 2,
                        (PartCubes.from(stud, 2) + PartCubes.to(stud, 2)) / 2))
            .sorted(
                (a, b) ->
                    a.get(0).equals(b.get(0))
                        ? a.get(1).compareTo(b.get(1))
                        : a.get(0).compareTo(b.get(0)))
            .toList();
    final List<List<Double>> expected = new ArrayList<>();
    for (final double y : List.of(2.0, 8.0, 13.5, 19.5, 25.0, 31.0)) {
      expected.add(List.of(y, 1.0));
      if (y == 2.0 || y == 31.0) {
        expected.add(List.of(y, 8.0));
      }
      expected.add(List.of(y, 15.0));
    }
    assertEquals(expected, front);
  }
}
