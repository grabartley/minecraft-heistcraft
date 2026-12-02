package com.grahambartley.heistcraft.block;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SaloonHingeTest {

  private static final double CLOSE = 1.0e-6;

  @ParameterizedTest
  @CsvSource({
    "NORTH, LEFT, 0.0, 0.5, 1",
    "NORTH, RIGHT, 1.0, 0.5, -1",
    "SOUTH, LEFT, 1.0, 0.5, 1",
    "SOUTH, RIGHT, 0.0, 0.5, -1",
    "EAST, LEFT, 0.5, 0.0, 1",
    "EAST, RIGHT, 0.5, 1.0, -1",
    "WEST, LEFT, 0.5, 1.0, 1",
    "WEST, RIGHT, 0.5, 0.0, -1"
  })
  void turnsAboutTheHingeTheBlockbenchOpenPoseUsed(
      final Direction facing,
      final DoorHinge hinge,
      final double x,
      final double z,
      final int forwardSign) {
    final Vec3d pivot = SaloonHinge.pivot(facing, hinge);

    assertEquals(x, pivot.x, CLOSE);
    assertEquals(0.0, pivot.y, CLOSE);
    assertEquals(z, pivot.z, CLOSE);
    assertEquals(forwardSign, SaloonHinge.forwardSign(hinge));
  }
}
