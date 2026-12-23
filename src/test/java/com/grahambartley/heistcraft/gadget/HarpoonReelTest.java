package com.grahambartley.heistcraft.gadget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HarpoonReelTest {

  @ParameterizedTest
  @CsvSource({"0.6, true", "1.4, true", "2.0, true", "2.01, false"})
  @DisplayName("a harpoon pulls a creature up to 2 blocks wide")
  void pulls(final double width, final boolean pulled) {
    assertEquals(pulled, HarpoonReel.pulls(width));
  }

  @Test
  @DisplayName("the load comes 0.8 blocks a tick towards the shooter")
  void step() {
    assertEquals(
        new Vec3d(-0.8, 0.0, 0.0), HarpoonReel.step(new Vec3d(10, 5, 5), new Vec3d(0, 5, 5)));
  }

  @Test
  @DisplayName("the last step never pulls the load past the shooter")
  void lastStep() {
    assertEquals(
        new Vec3d(0.0, 0.0, 0.5), HarpoonReel.step(new Vec3d(0, 0, 0), new Vec3d(0, 0, 0.5)));
  }
}
