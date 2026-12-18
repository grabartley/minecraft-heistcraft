package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SpotsPartTest {

  private final SpotsPart part = new SpotsPart();

  private List<Map<String, Object>> spots(final String at, final int width, final int height) {
    return part.cubes(
        Recipes.of("{'part':'spots','material':'s','proud':0.2,'at':" + at + "}"),
        Recipes.framed(width, height));
  }

  @Test
  void aSpotIsARoundDiscOnBothFaces() {
    final List<Map<String, Object>> cubes = spots("[[0.5,0.5,0.75]]", 1, 2);
    assertEquals(0, cubes.size() % 2);
    double widest = 0;
    for (final Map<String, Object> cube : cubes) {
      final boolean front = PartCubes.to(cube, 0) == 0;
      final boolean back = PartCubes.from(cube, 0) == 3;
      assertTrue(front || back);
      widest = Math.max(widest, PartCubes.to(cube, 2) - PartCubes.from(cube, 2));
      assertEquals(8, (PartCubes.from(cube, 2) + PartCubes.to(cube, 2)) / 2);
    }
    assertEquals(9, widest);
  }

  @Test
  void aSpotGrowsWithTheSmallerSideOfTheOpening() {
    final double wide = width(spots("[[0.5,0.5,0.3]]", 5, 2));
    final double tall = width(spots("[[0.5,0.5,0.3]]", 2, 5));
    assertEquals(wide, tall);
  }

  @ParameterizedTest
  @CsvSource({"0.95, 0.95", "0.0, 0.0", "0.5, 1.0"})
  void aSpotIsKeptInsideTheOpening(final double along, final double up) {
    for (final Map<String, Object> cube : spots("[[" + along + "," + up + ",0.6]]", 1, 2)) {
      assertTrue(PartCubes.from(cube, 2) >= 2 && PartCubes.to(cube, 2) <= 14, cube.toString());
      assertTrue(PartCubes.from(cube, 1) >= 4 && PartCubes.to(cube, 1) <= 30, cube.toString());
    }
  }

  @Test
  void spotsThatWouldTouchShrinkTogetherUntilAPixelSeparatesThem() {
    final List<SpotsPart.Disc> discs = discs("[[0.3,0.85,0.45],[0.28,0.5,0.3]]");
    final SpotsPart.Disc big = discs.get(0);
    final SpotsPart.Disc small = discs.get(1);
    assertTrue(big.radius() < 16, big.toString());
    assertTrue(
        Math.hypot(big.up() - small.up(), big.along() - small.along())
            >= big.radius() + small.radius() + 1,
        discs.toString());
  }

  @Test
  void spotsThatFitKeepTheirSize() {
    assertEquals(
        List.of(7.5, 7.5),
        discs("[[0.2,0.2,0.2],[0.8,0.8,0.2]]").stream().map(SpotsPart.Disc::radius).toList());
  }

  @Test
  void spotsOnOnePointCannotFit() {
    final IllegalArgumentException error =
        assertThrows(
            IllegalArgumentException.class, () -> spots("[[0.5,0.5,0.5],[0.5,0.5,0.5]]", 2, 3));
    assertTrue(error.getMessage().contains("2x3"), error.getMessage());
  }

  @Test
  void theSmallestSpotKeepsItsSize() {
    final List<Map<String, Object>> cubes =
        part.cubes(
            Recipes.of("{'part':'spots','material':'s','smallest':2,'at':[[0.5,0.5,0.05]]}"),
            Recipes.framed(1, 2));
    assertEquals(4, width(cubes));
  }

  @ParameterizedTest
  @CsvSource({"0", "-0.2", "1.5"})
  void refusesASpotAcrossNoShareOrMoreThanTheOpening(final double across) {
    assertThrows(IllegalArgumentException.class, () -> spots("[[0.5,0.5," + across + "]]", 1, 2));
  }

  @ParameterizedTest
  @CsvSource({"0", "-1"})
  void refusesASmallestSpotWithNoRadius(final double smallest) {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            part.cubes(
                Recipes.of(
                    "{'part':'spots','material':'s','smallest':"
                        + smallest
                        + ",'at':[[0.5,0.5,0.5]]}"),
                Recipes.framed(1, 2)));
  }

  @Test
  void noSpotsDrawNothing() {
    assertEquals(
        List.of(), part.cubes(Recipes.of("{'part':'spots','material':'s'}"), Recipes.framed(1, 2)));
  }

  private static List<SpotsPart.Disc> discs(final String at) {
    return SpotsPart.discs(
        SpotsPart.spots(Recipes.of("{'at':" + at + "}").get("at")), Recipes.framed(5, 5), 1);
  }

  private static double width(final List<Map<String, Object>> cubes) {
    return cubes.stream()
        .mapToDouble(cube -> PartCubes.to(cube, 2) - PartCubes.from(cube, 2))
        .max()
        .orElseThrow();
  }
}
