package com.grahambartley.moredoors.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class SlidingPanelShapesTest {

  private static final double EPSILON = 1.0e-9;

  private static Stream<Arguments> pockets() {
    return Stream.of(
        Arguments.of(Direction.NORTH, Direction.WEST, new Box(0, 0, 6.5 / 16, 0.5, 1, 9.5 / 16)),
        Arguments.of(Direction.NORTH, Direction.EAST, new Box(0.5, 0, 6.5 / 16, 1, 1, 9.5 / 16)),
        Arguments.of(Direction.EAST, Direction.NORTH, new Box(6.5 / 16, 0, 0, 9.5 / 16, 1, 0.5)),
        Arguments.of(Direction.WEST, Direction.SOUTH, new Box(6.5 / 16, 0, 0.5, 9.5 / 16, 1, 1)),
        Arguments.of(Direction.NORTH, Direction.UP, new Box(0, 0.5, 6.5 / 16, 1, 1, 9.5 / 16)),
        Arguments.of(Direction.EAST, Direction.UP, new Box(6.5 / 16, 0.5, 0, 9.5 / 16, 1, 1)));
  }

  private static void assertBox(final Box expected, final Box actual) {
    assertEquals(expected.minX, actual.minX, EPSILON);
    assertEquals(expected.minY, actual.minY, EPSILON);
    assertEquals(expected.minZ, actual.minZ, EPSILON);
    assertEquals(expected.maxX, actual.maxX, EPSILON);
    assertEquals(expected.maxY, actual.maxY, EPSILON);
    assertEquals(expected.maxZ, actual.maxZ, EPSILON);
  }

  @ParameterizedTest(name = "facing {0}, pocket {1}")
  @MethodSource("pockets")
  @DisplayName("a half covered cell is solid on its pocket side, centred in the jamb")
  void aHalfCoveredCellIsSolidOnItsPocketSide(
      final Direction facing, final Direction pocket, final Box expected) {
    assertBox(expected, SlidingPanelShapes.shapeFor(facing, pocket, 2).getBoundingBox());
  }

  @Test
  @DisplayName("a fully covered cell is a thin panel across the whole cell")
  void aFullyCoveredCellSpansTheCell() {
    assertBox(
        new Box(0, 0, 6.5 / 16, 1, 1, 9.5 / 16),
        SlidingPanelShapes.shapeFor(Direction.SOUTH, Direction.WEST, 4).getBoundingBox());
  }

  @Test
  @DisplayName("a cell the panel has left has no shape at all, so it can be walked through")
  void anUncoveredCellIsEmpty() {
    assertTrue(SlidingPanelShapes.shapeFor(Direction.NORTH, Direction.WEST, 0).isEmpty());
  }
}
