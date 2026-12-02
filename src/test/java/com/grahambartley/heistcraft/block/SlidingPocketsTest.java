package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.grahambartley.heistcraft.structure.DoorHinges;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SlidingPocketsTest {

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("a hinge at the first column pockets the panel before the first column")
  void aFirstColumnHingePocketsBackward(final Direction facing) {
    assertEquals(
        DoorOrientation.widthDirection(facing).getOpposite(),
        SlidingPockets.pocketDirection(facing, DoorHinges.hingedAtFirstColumn(facing)));
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("a hinge at the last column pockets the panel past the last column")
  void aLastColumnHingePocketsForward(final Direction facing) {
    assertEquals(
        DoorOrientation.widthDirection(facing),
        SlidingPockets.pocketDirection(facing, DoorHinges.hingedAtLastColumn(facing)));
  }
}
