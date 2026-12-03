package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafShadeTest {

  @ParameterizedTest
  @CsvSource({"16777215, 16, 1.0", "16711680, 16, 1.0", "16711680, 8, 0.0", "128, 0, 0.5019608"})
  @DisplayName("a tint colour is split into the share of each channel")
  void aTintIsSplitIntoChannels(final int colour, final int shift, final float share) {
    assertEquals(share, LeafShade.channel(colour, shift), 1.0e-6f);
  }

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
