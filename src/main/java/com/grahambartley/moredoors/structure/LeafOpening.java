package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.EmptyBlockView;

public record LeafOpening(Hinge hinge, float degreesWhenOpen) {

  public static final float QUARTER_TURN = 90.0f;
  private static final double WHOLE = 1.0 - 1.0e-6;

  public static LeafOpening of(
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
    final Vec3d corner = shut.intersection(swung).getCenter();
    final Hinge local = new Hinge(corner, sharedWholeAxis(shut, swung));
    final Vec3d to = swung.getCenter();
    final float degrees =
        local.turned(shut.getCenter(), QUARTER_TURN).distanceTo(to)
                <= local.turned(shut.getCenter(), -QUARTER_TURN).distanceTo(to)
            ? QUARTER_TURN
            : -QUARTER_TURN;
    return new LeafOpening(
        local.movedBy(Vec3d.of(structure.posAt(hingeColumn, 0).subtract(structure.origin()))),
        degrees);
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
