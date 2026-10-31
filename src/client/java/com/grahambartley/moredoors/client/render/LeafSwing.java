package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.block.AnimatedLeafDoor;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.World;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record LeafSwing(Vec3d pivot, Direction.Axis axis, float degreesWhenOpen, int width) {

  public static final float QUARTER_TURN = 90.0f;
  private static final double WHOLE = 1.0 - 1.0e-6;

  public static List<LeafSwing> of(final BaseDoorBlock block, final DoorStructure structure) {
    final List<LeafSwing> leaves = new ArrayList<>(2);
    final int count = structure.isDouble() ? 2 : 1;
    for (int leaf = 0; leaf < count; leaf++) {
      leaves.add(ofLeaf(block, structure, leaf));
    }
    return leaves;
  }

  public static Optional<LeafSwing> firstLeafAt(final World world, final BlockPos origin) {
    if (world == null
        || !(world.getBlockEntity(origin) instanceof AnimatedLeafBlockEntity entity)
        || !(entity.getCachedState().getBlock() instanceof BaseDoorBlock block)
        || !(block instanceof AnimatedLeafDoor)) {
      return Optional.empty();
    }
    return entity.structure().map(structure -> of(block, structure).get(0));
  }

  public static double progressAt(final World world, final BlockPos origin, final double tick) {
    return world != null
            && world.getBlockEntity(origin) instanceof AnimatedLeafBlockEntity entity
            && entity.getCachedState().getBlock() instanceof BaseDoorBlock block
        ? LeafEasing.eased(block, entity.motion().progressAt(tick))
        : 0.0;
  }

  private static LeafSwing ofLeaf(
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
    return new LeafSwing(pivot, axis, degrees, structure.leafWidth(leaf));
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

  public float degreesAt(final double progress) {
    return (float) (degreesWhenOpen * Math.max(0.0, Math.min(1.0, progress)));
  }

  public Quaternionf rotationAt(final double progress) {
    return rotation(axis, degreesAt(progress));
  }

  public Vec3d swing(final Vec3d point, final double progress) {
    return turned(point.subtract(pivot), axis, degreesAt(progress)).add(pivot);
  }
}
