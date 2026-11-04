package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HingeTest {

  private static final double EPSILON = 1.0e-5;

  @ParameterizedTest
  @CsvSource({
    "Y, 90, 2.0, 0.0, 1.0",
    "Y, -90, 2.0, 0.0, 3.0",
    "Y, 180, 1.0, 0.0, 2.0",
    "X, 90, 3.0, 0.0, 2.0",
    "Z, 90, 2.0, 1.0, 2.0"
  })
  @DisplayName("a point turns about the hinge by the right hand rule, as the game turns blocks")
  void turnsAPointAboutItsPivot(
      final Direction.Axis axis,
      final float degrees,
      final double x,
      final double y,
      final double z) {
    final Hinge hinge = new Hinge(new Vec3d(2.0, 0.0, 2.0), axis);

    final Vec3d turned = hinge.turned(new Vec3d(3.0, 0.0, 2.0), degrees);

    assertTrue(turned.distanceTo(new Vec3d(x, y, z)) < EPSILON, turned.toString());
  }

  @Test
  @DisplayName("a point on the pivot stays put")
  void thePivotStaysPut() {
    final Hinge hinge = new Hinge(new Vec3d(4.5, 1.0, -2.0), Direction.Axis.Y);

    assertTrue(hinge.turned(hinge.pivot(), 63.0f).distanceTo(hinge.pivot()) < EPSILON);
  }

  @Test
  @DisplayName("moving a hinge moves its pivot and keeps its axis")
  void movingKeepsTheAxis() {
    final Hinge moved = Hinge.at(Direction.Axis.X).movedBy(new Vec3d(1.0, 2.0, 3.0));

    assertEquals(new Hinge(new Vec3d(1.0, 2.0, 3.0), Direction.Axis.X), moved);
  }
}
