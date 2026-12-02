package com.grahambartley.heistcraft.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class DoorOrientationTest {

  @ParameterizedTest
  @CsvSource({"NORTH, EAST", "SOUTH, EAST", "EAST, SOUTH", "WEST, SOUTH"})
  @DisplayName("width runs across the doorway, never through it")
  void widthRunsAcrossTheDoorway(final Direction facing, final Direction expected) {
    assertEquals(expected, DoorOrientation.widthDirection(facing));
  }

  @ParameterizedTest
  @CsvSource({"NORTH, SOUTH", "EAST, WEST"})
  @DisplayName("two players facing each other through a doorway measure the same width axis")
  void oppositeFacingsShareAWidthAxis(final Direction facing, final Direction opposite) {
    assertEquals(DoorOrientation.widthDirection(facing), DoorOrientation.widthDirection(opposite));
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"UP", "DOWN"})
  @DisplayName("a door cannot face up or down, so the request is refused rather than guessed at")
  void verticalFacingIsRefused(final Direction facing) {
    assertThrows(IllegalArgumentException.class, () -> DoorOrientation.widthDirection(facing));
  }
}
