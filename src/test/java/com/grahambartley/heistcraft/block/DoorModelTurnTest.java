package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3f;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class DoorModelTurnTest {

  @ParameterizedTest
  @CsvSource({"EAST, 0", "SOUTH, 90", "WEST, 180", "NORTH, 270"})
  void turnsTheModelAsTheDoorBlockstatesDo(final Direction facing, final float degrees) {
    assertEquals(degrees, DoorModelTurn.degrees(facing));
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  void aPanelTurnedAlongItsWidthRunsItsLeafWidthThatWay(final Direction width) {
    final Vector3f along =
        RotationAxis.POSITIVE_Y
            .rotationDegrees(-DoorModelTurn.alongWidth(width))
            .transform(new Vector3f(0, 0, 1));
    assertEquals(width.getOffsetX(), along.x(), 1e-6);
    assertEquals(width.getOffsetZ(), along.z(), 1e-6);
  }
}
