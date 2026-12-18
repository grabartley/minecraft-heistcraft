package com.grahambartley.heistcraft.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RoomSightTest {

  @ParameterizedTest
  @CsvSource({
    "10,0,0, true",
    "10,0,9, true",
    "10,0,11, false",
    "0,0,10, false",
    "-10,0,0, false",
    "0.5,0,-0.5, true"
  })
  @DisplayName("a room is looked at when it sits within 45 degrees of the player's view")
  void faces(final double x, final double y, final double z, final boolean facing) {
    assertEquals(facing, RoomSight.faces(new Vec3d(1, 0, 0), new Vec3d(x, y, z)));
  }
}
