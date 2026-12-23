package com.grahambartley.heistcraft.client.render.gadget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RopeDrawingTest {

  private static final Vec3d FROM = new Vec3d(0, 10, 0);
  private static final Vec3d TO = new Vec3d(8, 10, 0);

  @Test
  @DisplayName("a rope meets both of its ends however much it sags")
  void meetsItsEnds() {
    assertEquals(FROM, RopeDrawing.point(FROM, TO, 0.5, 0.0));
    assertEquals(TO, RopeDrawing.point(FROM, TO, 0.5, 1.0));
  }

  @Test
  @DisplayName("a rope hangs lowest halfway")
  void sagsInTheMiddle() {
    assertEquals(new Vec3d(4, 9.5, 0), RopeDrawing.point(FROM, TO, 0.5, 0.5));
  }

  @ParameterizedTest
  @CsvSource({"1, 0, 0", "0, 1, 0", "0, -1, 0", "0, 0, 1"})
  @DisplayName("a rope has a width in every direction it can run, straight up included")
  void alwaysHasASide(final double x, final double y, final double z) {
    final Vec3d along = new Vec3d(x, y, z);
    final Vec3d side = RopeDrawing.side(along);
    assertEquals(1.0, side.length(), 1.0e-6);
    assertEquals(0.0, side.dotProduct(along), 1.0e-6);
  }
}
