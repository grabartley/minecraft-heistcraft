package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.LeafHinge;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public record SwingPose(
    Vec3d pivot, Direction.Axis axis, float degrees, BlockPos drawnAt, BlockState state) {

  public static SwingPose of(
      final DoorSwing swing, final SwingLeaf leaf, final SwingCell cell, final double now) {
    return new SwingPose(
        Vec3d.of(swing.key()).add(leaf.pivot()),
        leaf.axis(),
        ClientDoorSwings.degreesAt(swing, leaf, now),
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
