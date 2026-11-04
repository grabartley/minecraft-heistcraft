package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.Hinge;
import com.grahambartley.moredoors.structure.SwingCell;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public record SwingPose(Hinge hinge, float degrees, BlockPos drawnAt, BlockState state) {

  public static SwingPose of(final RunningLeaf running, final SwingCell cell, final double now) {
    return new SwingPose(
        running.leaf().hinge().movedBy(Vec3d.of(running.key())),
        running.degreesAt(now),
        cell.drawnAt(),
        cell.state());
  }

  public void applyTo(final MatrixStack matrices) {
    HingeMatrices.turn(matrices, hinge, degrees);
    matrices.translate(drawnAt.getX(), drawnAt.getY(), drawnAt.getZ());
  }
}
