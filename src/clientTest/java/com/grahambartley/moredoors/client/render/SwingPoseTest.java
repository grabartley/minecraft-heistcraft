package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.structure.Hinge;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.List;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SwingPoseTest {

  private static final double EPSILON = 1.0e-4;

  @Test
  @DisplayName("a pose taken from a running leaf turns about its hinge placed in the world")
  void aPoseFromARunningLeafUsesTheWorldHinge() {
    final RunningLeaf running =
        new RunningLeaf(
            new BlockPos(10, 64, 5),
            new SwingLeaf(
                new Hinge(new Vec3d(0.5, 0.0, 0.5), Direction.Axis.Y), 0, 90, 10, List.of()),
            0.0);

    final SwingPose pose =
        SwingPose.of(running, new SwingCell(new BlockPos(11, 64, 5), BlockPos.ORIGIN, null), 10.0);

    assertEquals(new Hinge(new Vec3d(10.5, 64.0, 5.5), Direction.Axis.Y), pose.hinge());
    assertEquals(90.0f, pose.degrees());
    assertEquals(new BlockPos(11, 64, 5), pose.drawnAt());
  }

  @Test
  @DisplayName("a point in the shut cell beside the hinge is drawn a quarter turn round it")
  void drawsTheShutCellTurnedAboutTheHinge() {
    final SwingPose pose =
        new SwingPose(
            new Hinge(new Vec3d(10.0, 64.0, 5.0), Direction.Axis.Y),
            90.0f,
            new BlockPos(11, 64, 5),
            null);
    final MatrixStack matrices = new MatrixStack();

    pose.applyTo(matrices);

    final Vec3d middle = HingeMatricesTest.drawnAt(matrices, new Vec3d(0.5, 0.5, 0.0));
    assertTrue(middle.distanceTo(new Vec3d(10.0, 64.5, 3.5)) < EPSILON, middle.toString());
    final Vec3d atHinge = HingeMatricesTest.drawnAt(matrices, new Vec3d(-1.0, 0.0, 0.0));
    assertTrue(atHinge.distanceTo(new Vec3d(10.0, 64.0, 5.0)) < EPSILON, atHinge.toString());
  }
}
