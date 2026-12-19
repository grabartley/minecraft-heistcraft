package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ThrownSpinTest {

  private static final double EPSILON = 1.0e-9;
  private static final double RADIUS = 0.1;

  @ParameterizedTest(name = "moving ({0}, {1}) faces yaw {2}")
  @CsvSource({"0, 1, 0", "-1, 0, 90", "0, -1, 180", "1, 0, -90"})
  @DisplayName("aiming faces the way the throw heads, in the game's yaw")
  void aimFacesTheHeading(final double x, final double z, final float yaw) {
    final ThrownSpin spin = new ThrownSpin();

    spin.aim(new Vec3d(x, 0.4, z));

    assertEquals(0.0f, MathHelper.wrapDegrees(spin.yaw() - yaw), 1.0e-4);
  }

  @Test
  @DisplayName("a throw straight up keeps the yaw it had")
  void aStraightThrowKeepsItsYaw() {
    final ThrownSpin spin = new ThrownSpin();
    spin.aim(new Vec3d(-1.0, 0.0, 0.0));

    spin.aim(new Vec3d(0.0, 1.0, 0.0));

    assertEquals(90.0f, spin.yaw(), 1.0e-4);
  }

  @Test
  @DisplayName("in the air it tumbles a fixed amount each tick, however far it flew")
  void itTumblesInTheAir() {
    final ThrownSpin spin = new ThrownSpin();

    spin.advance(new Vec3d(0.0, 0.0, 2.0), false);
    spin.advance(new Vec3d(0.0, -1.0, 0.0), false);

    assertEquals(2 * ThrownSpin.TUMBLE_PER_TICK, spin.turned(1.0f, RADIUS), EPSILON);
  }

  @Test
  @DisplayName("on the ground it turns by the distance rolled over its radius")
  void itRollsOnTheGround() {
    final ThrownSpin spin = new ThrownSpin();

    spin.advance(new Vec3d(0.3, 0.0, 0.4), true);

    assertEquals(0.5 / RADIUS, spin.turned(1.0f, RADIUS), EPSILON);
  }

  @Test
  @DisplayName("at rest on the ground it stays at the angle it stopped at")
  void itStaysPutAtRest() {
    final ThrownSpin spin = new ThrownSpin();
    spin.advance(new Vec3d(0.0, 0.0, 0.2), true);
    final double stopped = spin.turned(1.0f, RADIUS);

    spin.advance(Vec3d.ZERO, true);
    spin.advance(Vec3d.ZERO, true);

    assertEquals(stopped, spin.turned(0.0f, RADIUS), EPSILON);
    assertEquals(stopped, spin.turned(1.0f, RADIUS), EPSILON);
  }

  @Test
  @DisplayName("between ticks the turn moves smoothly from the last tick to this one")
  void itBlendsBetweenTicks() {
    final ThrownSpin spin = new ThrownSpin();
    spin.advance(new Vec3d(0.0, 0.0, 0.2), true);

    spin.advance(new Vec3d(0.0, 0.0, 0.2), true);

    assertEquals(0.25 / RADIUS, spin.turned(0.25f, RADIUS), EPSILON);
  }

  @Test
  @DisplayName("bouncing straight back keeps the axis and turns the spin the other way")
  void aBounceBackReversesTheSpin() {
    final ThrownSpin spin = new ThrownSpin();
    spin.advance(new Vec3d(0.0, 0.0, 0.3), true);

    spin.advance(new Vec3d(0.0, 0.0, -0.1), true);

    assertEquals(0.0f, spin.yaw(), 1.0e-4);
    assertEquals(0.2 / RADIUS, spin.turned(1.0f, RADIUS), EPSILON);
  }

  @Test
  @DisplayName("a glancing turn swings the axis to the new heading")
  void aGlancingTurnFollowsTheHeading() {
    final ThrownSpin spin = new ThrownSpin();
    spin.advance(new Vec3d(0.0, 0.0, 0.3), true);

    spin.advance(new Vec3d(-0.3, 0.0, 0.3), true);

    assertEquals(45.0f, spin.yaw(), 1.0e-4);
  }
}
