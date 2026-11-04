package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SwingPoseTest {

  private static final double EPSILON = 1.0e-4;
  private static final Vec3d PIVOT = new Vec3d(10.0, 64.0, 5.0);

  private static SwingPose pose(final float degrees) {
    return new SwingPose(PIVOT, Direction.Axis.Y, degrees, new BlockPos(10, 64, 5), null);
  }

  @Test
  @DisplayName("a point in the shut cell is carried a quarter turn about the hinge")
  void placesAPointAboutTheHinge() {
    final Vec3d placed = pose(90.0f).place(new Vec3d(1.0, 0.5, 0.0));

    assertTrue(placed.distanceTo(new Vec3d(10.0, 64.5, 4.0)) < EPSILON, placed.toString());
  }

  @ParameterizedTest
  @ValueSource(floats = {0.0f, 30.0f, -90.0f})
  @DisplayName("the drawing rotation turns a point just as placing it does")
  void rotationAgreesWithPlace(final float degrees) {
    final Vec3d inCell = new Vec3d(0.75, 0.25, 0.125);
    final Vector3f turned = pose(degrees).rotation().transform(new Vector3f(0.75f, 0.25f, 0.125f));

    assertTrue(
        PIVOT.add(turned.x(), turned.y(), turned.z()).distanceTo(pose(degrees).place(inCell))
            < EPSILON);
  }

  @Test
  @DisplayName("a pose taken from a running leaf turns about its hinge in the world")
  void aPoseFromARunningLeafUsesTheWorldHinge() {
    final RunningLeaf running =
        new RunningLeaf(
            new BlockPos(10, 64, 5),
            new SwingLeaf(new Vec3d(0.5, 0, 0.5), Direction.Axis.Y, 0, 90, 10, List.of()),
            0.0);

    final SwingPose pose =
        SwingPose.of(running, new SwingCell(new BlockPos(11, 64, 5), BlockPos.ORIGIN, null), 10.0);

    assertEquals(new Vec3d(10.5, 64.0, 5.5), pose.pivot());
    assertEquals(90.0f, pose.degrees());
    assertEquals(new BlockPos(11, 64, 5), pose.drawnAt());
  }
}
