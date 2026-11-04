package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record LeafHinge(Vec3d pivot, Direction.Axis axis, float degreesWhenOpen) {

  public static final float QUARTER_TURN = 90.0f;
  private static final double WHOLE = 1.0 - 1.0e-6;

  public static LeafHinge of(
      final BaseDoorBlock block, final DoorStructure structure, final int leaf) {
    final int hingeColumn = structure.hingeColumn(leaf);
    final BlockState closed =
        DoorStructurePlacer.stateFor(block, structure, hingeColumn, 0).with(DoorBlock.OPEN, false);
    final Box shut =
        closed.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN).getBoundingBox();
    final Box swung =
        closed
            .with(DoorBlock.OPEN, true)
            .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
            .getBoundingBox();
    final Direction.Axis axis = sharedWholeAxis(shut, swung);
    final Vec3d corner = shut.intersection(swung).getCenter();
    final Vec3d pivot =
        Vec3d.of(structure.posAt(hingeColumn, 0).subtract(structure.origin())).add(corner);
    final Vec3d from = shut.getCenter().subtract(corner);
    final Vec3d to = swung.getCenter().subtract(corner);
    final float degrees =
        turned(from, axis, QUARTER_TURN).distanceTo(to)
                <= turned(from, axis, -QUARTER_TURN).distanceTo(to)
            ? QUARTER_TURN
            : -QUARTER_TURN;
    return new LeafHinge(pivot, axis, degrees);
  }

  public static Quaternionf rotation(final Direction.Axis axis, final float degrees) {
    return switch (axis) {
      case X -> RotationAxis.POSITIVE_X.rotationDegrees(degrees);
      case Y -> RotationAxis.POSITIVE_Y.rotationDegrees(degrees);
      case Z -> RotationAxis.POSITIVE_Z.rotationDegrees(degrees);
    };
  }

  public static Vec3d turned(final Vec3d point, final Direction.Axis axis, final float degrees) {
    final Vector3f turned =
        rotation(axis, degrees)
            .transform(new Vector3f((float) point.x, (float) point.y, (float) point.z));
    return new Vec3d(turned.x(), turned.y(), turned.z());
  }

  private static Direction.Axis sharedWholeAxis(final Box shut, final Box swung) {
    for (final Direction.Axis axis : Direction.Axis.values()) {
      if (lengthAlong(shut, axis) >= WHOLE && lengthAlong(swung, axis) >= WHOLE) {
        return axis;
      }
    }
    throw new IllegalStateException("A leaf has to keep one whole side as it turns");
  }

  private static double lengthAlong(final Box box, final Direction.Axis axis) {
    return box.getMax(axis) - box.getMin(axis);
  }
}
