package com.grahambartley.heistcraft.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LookPlanTest {

  private static final String STONE = "stone";

  private record Around(
      Map<Integer, String> first, Map<Integer, String> last, Map<Integer, String> lintels)
      implements LookPlan.Surroundings<String> {

    @Override
    public Optional<String> firstJamb(final int row) {
      return Optional.ofNullable(first.get(row));
    }

    @Override
    public Optional<String> lastJamb(final int row) {
      return Optional.ofNullable(last.get(row));
    }

    @Override
    public Optional<String> lintel(final int column) {
      return Optional.ofNullable(lintels.get(column));
    }
  }

  private static LookGrid<String> plan(final int width, final int height, final Around around) {
    return LookPlan.plan(width, height, around, STONE);
  }

  private static Stream<Arguments> nearestJambs() {
    return Stream.of(
        Arguments.of(3, List.of("left", "left", "right")),
        Arguments.of(4, List.of("left", "left", "right", "right")),
        Arguments.of(5, List.of("left", "left", "left", "right", "right")),
        Arguments.of(1, List.of("left")));
  }

  @ParameterizedTest
  @MethodSource("nearestJambs")
  @DisplayName("a cell copies the nearer jamb in its row, and the first jamb on a tie")
  void copiesTheNearestJamb(final int width, final List<String> expected) {
    final LookGrid<String> grid =
        plan(
            width,
            2,
            new Around(Map.of(0, "left", 1, "left"), Map.of(0, "right", 1, "right"), Map.of()));

    for (int column = 0; column < width; column++) {
      assertEquals(expected.get(column), grid.at(column, 0));
    }
  }

  @Test
  @DisplayName("each row copies its own jamb, so a striped wall stays striped")
  void eachRowCopiesItsOwnJamb() {
    final LookGrid<String> grid =
        plan(1, 3, new Around(Map.of(0, "a", 1, "b", 2, "c"), Map.of(), Map.of()));

    assertEquals("a", grid.at(0, 0));
    assertEquals("b", grid.at(0, 1));
    assertEquals("c", grid.at(0, 2));
  }

  @Test
  @DisplayName("the top row takes the lintel when there is one to copy")
  void theTopRowTakesTheLintel() {
    final LookGrid<String> grid =
        plan(
            2,
            2,
            new Around(
                Map.of(0, "left", 1, "left"), Map.of(0, "right", 1, "right"), Map.of(0, "beam")));

    assertEquals("beam", grid.at(0, 1));
    assertEquals("right", grid.at(1, 1));
    assertEquals("left", grid.at(0, 0));
  }

  @Test
  @DisplayName("a cell with nothing to copy takes the closest cell that has a look")
  void aBareCellTakesTheClosestCell() {
    final LookGrid<String> grid = plan(3, 3, new Around(Map.of(0, "brick"), Map.of(), Map.of()));

    for (int column = 0; column < 3; column++) {
      for (int row = 0; row < 3; row++) {
        assertEquals("brick", grid.at(column, row));
      }
    }
  }

  @Test
  @DisplayName("a closer look beats a further one, along the row before across rows")
  void closerBeatsFurther() {
    final LookGrid<String> grid =
        plan(4, 3, new Around(Map.of(0, "low"), Map.of(2, "high"), Map.of()));

    assertEquals("low", grid.at(1, 1));
    assertEquals("high", grid.at(3, 1));
  }

  @Test
  @DisplayName("with nothing to copy anywhere the whole door is plain stone")
  void nothingToCopyIsStone() {
    final LookGrid<String> grid = plan(5, 5, new Around(Map.of(), Map.of(), Map.of()));

    assertEquals(25, grid.cells().stream().filter(STONE::equals).count());
  }
}
