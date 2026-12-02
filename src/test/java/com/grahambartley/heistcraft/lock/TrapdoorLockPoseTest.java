package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class TrapdoorLockPoseTest {

  private static final double EPSILON = 1.0e-6;

  @ParameterizedTest(name = "top half {0}, {1}")
  @CsvSource({"false,FRONT,0.2175", "false,BACK,-0.03", "true,FRONT,1.03", "true,BACK,0.7825"})
  @DisplayName("a shut trapdoor's lock sits just off the leaf, on the side it faces")
  void lockSitsJustOffTheShutLeaf(final boolean topHalf, final LockFace face, final double height) {
    final TrapdoorLockPose pose = TrapdoorLockPose.of(Direction.NORTH, topHalf, false, face);

    assertEquals(height, pose.offset().getY(), EPSILON);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("a shut lock sits towards the free edge, across from the hinge")
  void lockSitsTowardsTheFreeEdge(final Direction facing) {
    final Vec3d offset = TrapdoorLockPose.of(facing, false, false, LockFace.FRONT).offset();
    final Vec3d outFromCentre = offset.subtract(0.5, offset.getY(), 0.5);

    assertTrue(outFromCentre.dotProduct(Vec3d.of(facing.getVector())) > 0.0);
  }

  @ParameterizedTest(name = "{0} faces {1} degrees")
  @CsvSource({"FRONT,-90.0", "BACK,90.0"})
  @DisplayName("a shut lock lies flat against the side it faces")
  void shutLocksLieFlat(final LockFace face, final float pitch) {
    assertEquals(
        pitch, TrapdoorLockPose.of(Direction.NORTH, false, false, face).pitchDegrees(), EPSILON);
  }

  @ParameterizedTest(name = "top half {0}")
  @CsvSource({"false,0.6875", "true,0.3125"})
  @DisplayName("an open lock stands on the leaf near its free edge")
  void openLocksStandUp(final boolean topHalf, final double height) {
    final TrapdoorLockPose pose =
        TrapdoorLockPose.of(Direction.NORTH, topHalf, true, LockFace.FRONT);

    assertEquals(0.0f, pose.pitchDegrees(), EPSILON);
    assertEquals(height, pose.offset().getY(), EPSILON);
  }

  @ParameterizedTest(name = "top half {0}, {1}")
  @CsvSource({"false,FRONT,64", "false,BACK,63", "true,FRONT,65", "true,BACK,64"})
  @DisplayName("a shut lock takes its light from the cell it sits in")
  void lightComesFromTheCellTheLockIsIn(
      final boolean topHalf, final LockFace face, final int litY) {
    final BlockPos lit =
        TrapdoorLockPose.of(Direction.NORTH, topHalf, false, face)
            .litCell(new BlockPos(10, 64, 10));

    assertEquals(new BlockPos(10, litY, 10), lit);
  }
}
