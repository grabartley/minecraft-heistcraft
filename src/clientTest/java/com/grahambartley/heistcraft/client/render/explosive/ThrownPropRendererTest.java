package com.grahambartley.heistcraft.client.render.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.explosive.ThrownSpin;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ThrownPropRendererTest {

  private static final float EPSILON = 1.0e-4f;
  private static final float RADIUS = 0.1f;

  private static Vector3f top(final ThrownSpin spin, final boolean onItsSide) {
    return new Vector3f(0.0f, 1.0f, 0.0f)
        .rotate(ThrownPropRenderer.tumbling(spin, onItsSide, RADIUS, 1.0f));
  }

  private static void assertVector(final Vector3f expected, final Vector3f actual) {
    assertEquals(expected.x, actual.x, EPSILON);
    assertEquals(expected.y, actual.y, EPSILON);
    assertEquals(expected.z, actual.z, EPSILON);
  }

  @Test
  @DisplayName("a grenade lies with its long axis level and across the way it travels")
  void aGrenadeLiesAcrossItsPath() {
    final ThrownSpin spin = new ThrownSpin();
    spin.aim(new Vec3d(0.0, 0.0, 1.0));

    assertVector(new Vector3f(-1.0f, 0.0f, 0.0f), top(spin, true));
  }

  @Test
  @DisplayName("a grenade rolling east lies along the north to south line")
  void aGrenadeRollingEastLiesNorthSouth() {
    final ThrownSpin spin = new ThrownSpin();
    spin.aim(new Vec3d(1.0, 0.0, 0.0));

    assertEquals(0.0f, top(spin, true).x, EPSILON);
    assertEquals(0.0f, top(spin, true).y, EPSILON);
    assertEquals(1.0f, Math.abs(top(spin, true).z), EPSILON);
  }

  @Test
  @DisplayName("before it turns, a sticky bomb flies upright")
  void aStickyBombStartsUpright() {
    final ThrownSpin spin = new ThrownSpin();
    spin.aim(new Vec3d(0.0, 0.0, 1.0));

    assertVector(new Vector3f(0.0f, 1.0f, 0.0f), top(spin, false));
  }

  @Test
  @DisplayName("a quarter turn tips the top forward, the way it is going")
  void aQuarterTurnTipsForward() {
    final ThrownSpin spin = new ThrownSpin();
    spin.advance(new Vec3d(-RADIUS * Math.PI / 2, 0.0, 0.0), true);

    assertVector(new Vector3f(-1.0f, 0.0f, 0.0f), top(spin, false));
  }
}
