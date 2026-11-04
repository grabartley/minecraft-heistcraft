package com.grahambartley.moredoors.structure;

import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record Hinge(Vec3d pivot, Direction.Axis axis) {

  public static Hinge at(final Direction.Axis axis) {
    return new Hinge(Vec3d.ZERO, axis);
  }

  public Quaternionf rotation(final float degrees) {
    return switch (axis) {
      case X -> RotationAxis.POSITIVE_X.rotationDegrees(degrees);
      case Y -> RotationAxis.POSITIVE_Y.rotationDegrees(degrees);
      case Z -> RotationAxis.POSITIVE_Z.rotationDegrees(degrees);
    };
  }

  public Vec3d turned(final Vec3d point, final float degrees) {
    final Vec3d fromPivot = point.subtract(pivot);
    final Vector3f turned =
        rotation(degrees)
            .transform(new Vector3f((float) fromPivot.x, (float) fromPivot.y, (float) fromPivot.z));
    return new Vec3d(turned.x(), turned.y(), turned.z()).add(pivot);
  }

  public Hinge movedBy(final Vec3d offset) {
    return new Hinge(pivot.add(offset), axis);
  }
}
