package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CarvingTest {

  private static Map<String, Object> slab() {
    return Cubes.carved(
        Cubes.keeping(
            Cubes.cube("s", new Span(0, 3), new Span(0, 32), new Span(0, 16)),
            List.of("west", "east")));
  }

  private static double area(final List<Map<String, Object>> cubes) {
    return cubes.stream()
        .mapToDouble(
            cube ->
                (PartCubes.to(cube, 1) - PartCubes.from(cube, 1))
                    * (PartCubes.to(cube, 2) - PartCubes.from(cube, 2)))
        .sum();
  }

  @Test
  void aHoleInTheMiddleLeavesFourPiecesRoundIt() {
    final List<Map<String, Object>> cubes =
        Carving.carve(
            new ArrayList<>(List.of(slab(), Cubes.hole(new Span(10, 20), new Span(4, 12)))));
    assertEquals(4, cubes.size());
    assertEquals(32 * 16 - 10 * 8, area(cubes));
    for (final Map<String, Object> cube : cubes) {
      assertFalse(cube.containsKey(Carving.CARVED));
      assertEquals(List.of("west", "east"), cube.get("keep"));
      assertEquals("s", cube.get("name"));
    }
  }

  @Test
  void aHoleAtTheEdgeLeavesOnlyThePiecesThatHaveRoom() {
    final List<Map<String, Object>> cubes =
        Carving.carve(new ArrayList<>(List.of(slab(), Cubes.hole(new Span(0, 8), new Span(0, 4)))));
    assertEquals(2, cubes.size());
    assertEquals(32 * 16 - 8 * 4, area(cubes));
  }

  @Test
  void aHoleCarvesOnlyCubesMarkedForIt() {
    final Map<String, Object> rim =
        Cubes.cube("r", new Span(0, 3), new Span(10, 20), new Span(4, 12));
    final List<Map<String, Object>> cubes =
        Carving.carve(new ArrayList<>(List.of(rim, Cubes.hole(new Span(10, 20), new Span(4, 12)))));
    assertEquals(List.of(rim), cubes);
  }

  @Test
  void aHoleThatMissesLeavesTheCubeWhole() {
    final List<Map<String, Object>> cubes =
        Carving.carve(
            new ArrayList<>(List.of(slab(), Cubes.hole(new Span(40, 50), new Span(4, 12)))));
    assertEquals(1, cubes.size());
    assertEquals(32 * 16, area(cubes));
  }

  @Test
  void holesCutInTurnAndAreNeverDrawn() {
    final List<Map<String, Object>> cubes =
        Carving.carve(
            new ArrayList<>(
                List.of(
                    slab(),
                    Cubes.hole(new Span(10, 12), new Span(6, 10)),
                    Cubes.hole(new Span(12, 14), new Span(4, 12)))));
    assertEquals(32 * 16 - 2 * 4 - 2 * 8, area(cubes));
    assertFalse(cubes.stream().anyMatch(cube -> Carving.HOLE.equals(cube.get("name"))));
  }

  @Test
  void leavesTheCubesItIsGivenUntouched() {
    final Map<String, Object> slab = slab();
    final Map<String, Object> before = Map.copyOf(slab);
    Carving.carve(new ArrayList<>(List.of(slab, Cubes.hole(new Span(10, 20), new Span(4, 12)))));
    assertEquals(before, slab);
  }
}
