package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Direction;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorModelTurnTest {

  @ParameterizedTest
  @CsvSource({"EAST, 0", "SOUTH, 90", "WEST, 180", "NORTH, 270"})
  void turnsTheModelAsTheDoorBlockstatesDo(final Direction facing, final float degrees) {
    assertEquals(degrees, DoorModelTurn.degrees(facing));
  }
}
