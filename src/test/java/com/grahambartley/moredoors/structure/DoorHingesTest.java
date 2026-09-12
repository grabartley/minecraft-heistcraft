package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DoorHingesTest {

  private static final Direction UNROTATED_LEFT_HINGE_SIDE = Direction.NORTH;

  private static List<Arguments> facings() {
    return List.of(
        Arguments.of(Direction.EAST, DoorHinge.LEFT),
        Arguments.of(Direction.NORTH, DoorHinge.LEFT),
        Arguments.of(Direction.SOUTH, DoorHinge.RIGHT),
        Arguments.of(Direction.WEST, DoorHinge.RIGHT));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("the hinge value at the first column follows the blockstate rotation table")
  void theFirstColumnHingeFollowsTheRotationTable(
      final Direction facing, final DoorHinge expected) {
    assertEquals(expected, DoorHinges.hingedAtFirstColumn(facing));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("facings")
  @DisplayName("the two ends of a double door hinge on opposite sides so the leaves part")
  void theTwoEndsHingeOnOppositeSides(final Direction facing) {
    assertNotEquals(DoorHinges.hingedAtFirstColumn(facing), DoorHinges.hingedAtLastColumn(facing));
  }
}
