package com.grahambartley.heistcraft.hatch;

import com.grahambartley.heistcraft.structure.DoorLeafSplit;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class HatchLayout {

  private HatchLayout() {}

  public static DoorStructure structureFor(
      final HatchOpening opening, final Direction playerFacing, final boolean splitting) {
    final int longer = Math.max(opening.sizeX(), opening.sizeZ());
    final int shorter = Math.min(opening.sizeX(), opening.sizeZ());
    final boolean splits = splitting && longer % 2 == 0;
    final Direction.Axis columnAxis = columnAxis(opening, playerFacing, splits);
    final Direction columns = columnDirection(columnAxis, playerFacing, splits);
    final int width = splits ? longer : shorter;
    final int height = splits ? shorter : longer;
    return new DoorStructure(
        originOf(opening, columns),
        columns,
        width,
        height,
        DoorLeafSplit.leftLeafWidth(width, splits),
        DoorMotion.HATCH);
  }

  private static Direction.Axis columnAxis(
      final HatchOpening opening, final Direction playerFacing, final boolean splits) {
    if (opening.sizeX() == opening.sizeZ()) {
      return playerFacing.getAxis();
    }
    final Direction.Axis longerAxis =
        opening.sizeX() > opening.sizeZ() ? Direction.Axis.X : Direction.Axis.Z;
    if (splits) {
      return longerAxis;
    }
    return longerAxis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
  }

  private static Direction columnDirection(
      final Direction.Axis columnAxis, final Direction playerFacing, final boolean splits) {
    if (splits || playerFacing.getAxis() != columnAxis) {
      return Direction.from(columnAxis, Direction.AxisDirection.POSITIVE);
    }
    return playerFacing.getOpposite();
  }

  private static BlockPos originOf(final HatchOpening opening, final Direction columns) {
    final Direction rows = columns.rotateYClockwise();
    final boolean fromFarX = columns.getOffsetX() < 0 || rows.getOffsetX() < 0;
    final boolean fromFarZ = columns.getOffsetZ() < 0 || rows.getOffsetZ() < 0;
    return opening
        .corner()
        .add(fromFarX ? opening.sizeX() - 1 : 0, 0, fromFarZ ? opening.sizeZ() - 1 : 0);
  }
}
