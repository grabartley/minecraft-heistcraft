package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafShadeTest {

  @ParameterizedTest
  @CsvSource({
    "WEST, 0, WEST",
    "WEST, 90, NORTH",
    "WEST, 180, EAST",
    "WEST, 270, SOUTH",
    "NORTH, 90, EAST",
    "EAST, 360, EAST",
    "UP, 90, UP",
    "DOWN, 270, DOWN"
  })
  @DisplayName("a face is shaded by where it points once the leaf is turned to its facing")
  void aFaceIsShadedByWhereItPointsOnceTurned(
      final Direction face, final int degrees, final Direction expected) {
    assertEquals(expected, LeafShade.turned(face, degrees));
  }
}
