package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.LeafHinge;
import com.grahambartley.moredoors.structure.SwingCell;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public record SwingPose(
    Vec3d pivot, Direction.Axis axis, float degrees, BlockPos drawnAt, BlockState state) {

  public static SwingPose of(final RunningLeaf running, final SwingCell cell, final double now) {
    return new SwingPose(
        Vec3d.of(running.key()).add(running.leaf().pivot()),
        running.leaf().axis(),
        running.degreesAt(now),
        cell.drawnAt(),
        cell.state());
  }

  public Quaternionf rotation() {
    return LeafHinge.rotation(axis, degrees);
  }

  public Vec3d place(final Vec3d inClosedCell) {
    return LeafHinge.turned(Vec3d.of(drawnAt).add(inClosedCell).subtract(pivot), axis, degrees)
        .add(pivot);
  }
}
