package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockSwingTest {

  private static final double TOLERANCE = 1.0e-6;

  private static final Direction[] LEVEL = {
    Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
  };

  @Test
  @DisplayName("a thick leaf swings about its own corner, so a face ends up on the open leaf")
  void aThickLeafSwingsAboutItsOwnCorner() {
    final Vec3d onTheOuterFace = new Vec3d(0.0, 1.0, 0.5);

    final Vec3d swung = LockSwing.swing(onTheOuterFace, Direction.EAST, DoorHinge.RIGHT, 0.25);

    assertEquals(0.5, swung.getX(), TOLERANCE);
    assertEquals(0.75, swung.getZ(), TOLERANCE);
  }

  @Test
  @DisplayName("a shut door leaves the lock exactly where it was placed")
  void aShutDoorDoesNotTurnTheLock() {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        assertEquals(0.0f, LockSwing.turnDegrees(false, facing, hinge), TOLERANCE);
      }
    }
  }

  @ParameterizedTest
  @EnumSource(DoorHinge.class)
  @DisplayName("an open door turns the lock a quarter turn, the way the leaf swung")
  void anOpenDoorTurnsAQuarterTurn(final DoorHinge hinge) {
    for (final Direction facing : LEVEL) {
      assertEquals(
          LockSwing.QUARTER_TURN,
          Math.abs(LockSwing.turnDegrees(true, facing, hinge)),
          TOLERANCE,
          facing + " " + hinge + " should swing a quarter turn");
    }
  }

  @ParameterizedTest
  @EnumSource(DoorHinge.class)
  @DisplayName("the two hinge sides swing opposite ways")
  void theHingeSidesSwingOppositeWays(final DoorHinge hinge) {
    for (final Direction facing : LEVEL) {
      final float thisWay = LockSwing.turnDegrees(true, facing, hinge);
      final float otherWay =
          LockSwing.turnDegrees(
              true, facing, hinge == DoorHinge.LEFT ? DoorHinge.RIGHT : DoorHinge.LEFT);
      assertEquals(-thisWay, otherWay, TOLERANCE, facing + " hinges should swing apart");
    }
  }

  @Test
  @DisplayName("the lock stays the same distance from the hinge post when the door swings")
  void swingingKeepsTheLockOnItsLeaf() {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final Vec3d shut = LockPlacement.offsetFrom(facing, hinge, 1);
        final Vec3d swung = LockSwing.swing(shut, facing, hinge);
        final Vec3d pivot = LockSwing.hingePost(facing, hinge);

        assertEquals(
            reach(shut, pivot),
            reach(swung, pivot),
            TOLERANCE,
            facing + " " + hinge + " moved the lock off its leaf");
        assertEquals(shut.getY(), swung.getY(), TOLERANCE, "a swing never lifts the lock");
      }
    }
  }

  @Test
  @DisplayName("a swung lock ends up somewhere else, so an open door does not draw it shut")
  void swingingActuallyMovesTheLock() {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final Vec3d shut = LockPlacement.offsetFrom(facing, hinge, 1);

        assertTrue(
            shut.squaredDistanceTo(LockSwing.swing(shut, facing, hinge)) > 0.25,
            facing + " " + hinge + " left the lock where the shut door had it");
      }
    }
  }

  private static double reach(final Vec3d point, final Vec3d pivot) {
    final double dx = point.getX() - pivot.getX();
    final double dz = point.getZ() - pivot.getZ();
    return Math.sqrt(dx * dx + dz * dz);
  }

  @Test
  @DisplayName("the lock model turns the same way its position swings, by vanilla's own rotation")
  void theModelTurnsWithTheLeaf() {
    for (final Direction facing : LEVEL) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        final Vec3d pivot = LockSwing.hingePost(facing, hinge);
        final Vec3d swung =
            LockSwing.swing(pivot.add(1.0, 0.0, 0.0), facing, hinge).subtract(pivot);
        final Vector3f turned =
            RotationAxis.POSITIVE_Y
                .rotationDegrees(LockSwing.turnDegrees(true, facing, hinge))
                .transform(new Vector3f(1.0f, 0.0f, 0.0f));

        assertEquals(turned.x(), swung.getX(), TOLERANCE, facing + " " + hinge + " x");
        assertEquals(turned.z(), swung.getZ(), TOLERANCE, facing + " " + hinge + " z");
      }
    }
  }
}
