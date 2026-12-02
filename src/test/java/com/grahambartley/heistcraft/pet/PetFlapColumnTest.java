package com.grahambartley.heistcraft.pet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class PetFlapColumnTest {

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("an odd width puts the flap in the centre column whichever way the door faces")
  void anOddWidthUsesTheCentreColumn(final Direction facing) {
    assertEquals(0, PetFlapColumn.of(1, facing));
    assertEquals(1, PetFlapColumn.of(3, facing));
    assertEquals(2, PetFlapColumn.of(5, facing));
  }

  private static Stream<Arguments> evenWidths() {
    return Stream.of(
        Arguments.of(Direction.NORTH, 2, 0),
        Arguments.of(Direction.EAST, 2, 0),
        Arguments.of(Direction.SOUTH, 2, 1),
        Arguments.of(Direction.WEST, 2, 1),
        Arguments.of(Direction.NORTH, 4, 1),
        Arguments.of(Direction.SOUTH, 4, 2));
  }

  @ParameterizedTest(name = "{0} {1} wide")
  @MethodSource("evenWidths")
  @DisplayName("an even width puts the flap just left of the centre line, as the placer saw it")
  void anEvenWidthUsesTheColumnLeftOfCentre(
      final Direction facing, final int width, final int column) {
    assertEquals(column, PetFlapColumn.of(width, facing));
  }

  @Test
  @DisplayName("columns run to the placer's right only when the width direction is their right")
  void columnsRunRightwardOnlyWhenWidthIsToTheRight() {
    assertEquals(true, PetFlapColumn.columnsRunRightward(Direction.NORTH));
    assertEquals(false, PetFlapColumn.columnsRunRightward(Direction.SOUTH));
  }

  @Test
  @DisplayName("a door with no width has no flap")
  void aDoorWithNoWidthHasNoFlap() {
    assertThrows(IllegalArgumentException.class, () -> PetFlapColumn.of(0, Direction.NORTH));
  }
}
