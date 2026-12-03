package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
            Recipes.of("{'name':'s','from':[-0.3,0,0],'to':[3.3,32,2]}"),
            Recipes.of("{'name':'s','from':[-0.3,0,14],'to':[3.3,32,16]}"),
            Recipes.of("{'name':'r','from':[-0.3,0,2],'to':[3.3,4,14]}"),
            Recipes.of("{'name':'r','from':[-0.3,30,2],'to':[3.3,32,14]}")),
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
}
