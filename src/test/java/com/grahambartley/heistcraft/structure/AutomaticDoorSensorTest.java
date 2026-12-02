package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AutomaticDoorSensorTest {

  private static final BlockPos ORIGIN = new BlockPos(10, 64, -3);

  private static Stream<Arguments> boxes() {
    return Stream.of(
        Arguments.of(Direction.NORTH, new Box(10, 64, -6, 12, 66, 1)),
        Arguments.of(Direction.SOUTH, new Box(10, 64, -6, 12, 66, 1)),
        Arguments.of(Direction.EAST, new Box(7, 64, -3, 14, 66, -1)));
  }

  @ParameterizedTest(name = "facing {0}")
  @MethodSource("boxes")
  @DisplayName("a player is looked for in front of either face, as wide and tall as the doorway")
  void playersAreLookedForInFrontOfEitherFace(final Direction facing, final Box expected) {
    final DoorStructure door = new DoorStructure(ORIGIN, facing, 2, 2, 2, DoorMotion.PART);

    assertEquals(expected, AutomaticDoorSensor.detectionBox(door, 3));
  }

  @Test
  @DisplayName("a door looks for players once every ten ticks, no more")
  void aDoorLooksOnceEveryTenTicks() {
    int checks = 0;
    for (long tick = 0; tick < 200; tick++) {
      if (AutomaticDoorSensor.isCheckTick(tick, ORIGIN)) {
        checks++;
      }
    }

    assertEquals(200 / AutomaticDoorSensor.CHECK_EVERY_TICKS, checks);
  }

  @Test
  @DisplayName("doors in different places look on different ticks, so a row of them is spread out")
  void doorsInDifferentPlacesLookOnDifferentTicks() {
    long first = 0;
    while (!AutomaticDoorSensor.isCheckTick(first, ORIGIN)) {
      first++;
    }
    long neighbour = 0;
    while (!AutomaticDoorSensor.isCheckTick(neighbour, ORIGIN.east())) {
      neighbour++;
    }

    assertEquals(
        1, Math.abs(first - neighbour) % AutomaticDoorSensor.CHECK_EVERY_TICKS == 0 ? 0 : 1);
  }
}
