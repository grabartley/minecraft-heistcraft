package com.grahambartley.heistcraft.vault.kit.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GrapplePathTest {

  private static final double CLOSE = 1.0e-9;

  @ParameterizedTest
  @CsvSource({"1.0,4", "6.0,4", "7.5,5", "15.0,10", "24.0,16", "40.0,19"})
  @DisplayName("a pull lasts longer with distance but never reaches one second")
  void pullTicks(final double distance, final int ticks) {
    assertEquals(ticks, GrapplePath.pullTicks(Vec3d.ZERO, new Vec3d(0.0, distance, 0.0)));
    assertTrue(ticks < 20);
  }

  @Test
  @DisplayName("each step covers an even share of what is left, so the pull lands on time")
  void stepsLandOnTime() {
    final Vec3d to = new Vec3d(3.0, 18.0, -6.0);
    final int ticks = GrapplePath.pullTicks(Vec3d.ZERO, to);
    Vec3d at = Vec3d.ZERO;
    for (int left = ticks; left > 0; left--) {
      at = at.add(GrapplePath.step(at, to, left));
    }
    assertTrue(at.distanceTo(to) < CLOSE);
    assertTrue(GrapplePath.arrived(at, to));
  }

  @Test
  @DisplayName("no step is taken once arrived or out of time")
  void noStepWhenDone() {
    final Vec3d to = new Vec3d(0.0, 10.0, 0.0);
    assertEquals(Vec3d.ZERO, GrapplePath.step(to.add(0.0, 0.2, 0.0), to, 5));
    assertEquals(Vec3d.ZERO, GrapplePath.step(Vec3d.ZERO, to, 0));
  }

  @Test
  @DisplayName("arrival needs the climber within a third of a block")
  void arrival() {
    final Vec3d to = new Vec3d(0.0, 10.0, 0.0);
    assertTrue(GrapplePath.arrived(new Vec3d(0.0, 9.7, 0.0), to));
    assertFalse(GrapplePath.arrived(new Vec3d(0.0, 9.5, 0.0), to));
  }

  @Test
  @DisplayName("the hook reaches 24 blocks and cools down for 2 seconds, as KIT-5 says")
  void rangeAndCooldown() {
    assertEquals(24.0, GrapplePath.RANGE);
    assertEquals(40, GrapplePath.COOLDOWN_TICKS);
  }
}
