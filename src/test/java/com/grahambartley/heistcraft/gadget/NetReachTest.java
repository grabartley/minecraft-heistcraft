package com.grahambartley.heistcraft.gadget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NetReachTest {

  private static final double CLOSE = 1.0e-6;

  @ParameterizedTest
  @CsvSource({"0, 0.25", "2, 0.6", "4, 0.95", "40, 0.95"})
  @DisplayName("a net is folded as it leaves and fully open after 4 ticks")
  void opens(final float age, final double halfWidth) {
    assertEquals(halfWidth, NetReach.halfWidth(age), CLOSE);
  }

  @ParameterizedTest
  @CsvSource({"3, 3", "-2, 0", "15, 10"})
  @DisplayName("the nearest point on the way never lies before its start or past its end")
  void nearest(final double beside, final double along) {
    final Vec3d nearest =
        NetReach.nearestOnPath(Vec3d.ZERO, new Vec3d(0.0, 0.0, 10.0), new Vec3d(4.0, 1.0, beside));
    assertEquals(new Vec3d(0.0, 0.0, along), nearest);
  }

  @ParameterizedTest
  @CsvSource({
    "crosses its edge, 1.5, -3, 3, true",
    "starts already touching, 1.5, 0, 3, true",
    "passes too far to the side, 2.5, -3, 3, false",
    "stops short, 0, -5, -3, false"
  })
  @DisplayName("a net touches a target its edge reaches on the way, even one it starts against")
  void sweeps(
      final String how,
      final double beside,
      final double from,
      final double to,
      final boolean touches) {
    final Box target = new Box(-1.0, -1.0, -1.0, 1.0, 1.0, 1.0);
    assertEquals(
        touches,
        NetReach.sweeps(target, new Vec3d(beside, 0.0, from), new Vec3d(beside, 0.0, to), 0.95),
        how);
  }

  @Test
  @DisplayName("a net that is not moving has only its own spot on the way")
  void standingStill() {
    final Vec3d here = new Vec3d(1.0, 2.0, 3.0);
    assertEquals(here, NetReach.nearestOnPath(here, here, Vec3d.ZERO));
  }
}
