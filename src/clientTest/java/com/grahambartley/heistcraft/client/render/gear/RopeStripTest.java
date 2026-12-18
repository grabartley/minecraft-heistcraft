package com.grahambartley.heistcraft.client.render.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RopeStripTest {

  private static final double CLOSE = 1.0e-9;

  @ParameterizedTest
  @CsvSource({"1,0,0", "0,0,1", "0.6,0.8,0", "0,1,0", "0,-1,0", "0.1,0.995,0"})
  @DisplayName("the rope's width lies square to the rope and has unit length, even straight up")
  void acrossIsSquare(final double x, final double y, final double z) {
    final Vec3d along = new Vec3d(x, y, z).normalize();
    final Vec3d across = RopeStrip.across(along);
    assertEquals(0.0, across.dotProduct(along), CLOSE);
    assertEquals(1.0, across.length(), CLOSE);
  }

  @Test
  @DisplayName("neighbouring segments are shaded apart so the rope reads as twisted")
  void twisted() {
    assertNotEquals(RopeStrip.shade(0), RopeStrip.shade(1));
    assertEquals(RopeStrip.shade(0), RopeStrip.shade(2));
  }
}
