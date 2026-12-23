package com.grahambartley.heistcraft.gadget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ZiplineRideEntityTest {

  @ParameterizedTest
  @CsvSource({"0, 0", "0.6, 0.6", "9.6, 9.6", "10, 10", "10.4, 10"})
  @DisplayName("a rider follows the rope and stops at its far end")
  void along(final double gone, final double reached) {
    assertEquals(
        new Vec3d(3.0, 70.0, reached),
        ZiplineRideEntity.along(new Vec3d(3, 70, 0), new Vec3d(3, 70, 10), gone));
  }
}
