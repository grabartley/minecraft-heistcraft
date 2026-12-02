package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.DoorSegment;
import com.grahambartley.heistcraft.block.StructureBlock;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.frame.RefusalReason;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class DoorStructurePlacer {

  private DoorStructurePlacer() {}

  public static Optional<DoorStructure> place(
      final ServerWorld world,
      final BaseDoorBlock block,
      final Opening opening,
      final boolean splitting) {
    return place(world, block, structureFor(opening, splitting));
  }

  public static Optional<DoorStructure> place(
      final ServerWorld world, final StructureBlock block, final DoorStructure structure) {
    if (refusalFor(world, structure).isPresent()) {
      return Optional.empty();
    }

    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final BlockPos pos = structure.posAt(column, row);
        world.setBlockState(pos, block.closedCell(structure, column, row), Block.NOTIFY_ALL);
      }
    }

    DoorStructures.attach(world, structure);
    block.onStructurePlaced(world, structure);
    return Optional.of(structure);
  }

  public static void placeRegardless(
      final ServerWorld world, final StructureBlock block, final DoorStructure structure) {
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        world.setBlockState(
            structure.posAt(column, row),
            block.closedCell(structure, column, row),
            Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
      }
    }
    DoorStructures.attach(world, structure);
    block.onStructurePlaced(world, structure);
  }

  public static Optional<RefusalReason> refusalFor(
      final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.positions()) {
      if (!world.getBlockState(pos).isReplaceable()) {
        return Optional.of(RefusalReason.DOORWAY_OBSTRUCTED);
      }
    }
    if (structure.motion().lowers()) {
      return Optional.empty();
    }
    if (structure.motion().slidesSideways()) {
      return SlidingDoorLayout.hasWallFor(world, structure)
          ? Optional.empty()
          : Optional.of(RefusalReason.NO_WALL_TO_SLIDE_INTO);
    }
    for (final BlockPos pos : structure.swingOnlyPositions()) {
      if (!world.getBlockState(pos).isReplaceable()) {
        return Optional.of(RefusalReason.NO_ROOM_TO_SWING);
      }
    }
    return structure.motion().isHatch() || hasFloorUnderItsSwing(world, structure)
        ? Optional.empty()
        : Optional.of(RefusalReason.NO_FLOOR_TO_SWING_OVER);
  }

  public static Optional<RefusalReason> refusalFor(
      final ServerWorld world, final Opening opening, final boolean splitting) {
    return refusalFor(world, structureFor(opening, splitting));
  }

  public static DoorStructure structureFor(final Opening opening, final boolean splitting) {
    return new DoorStructure(
        opening.origin(),
        opening.facing(),
        opening.width(),
        opening.height(),
        DoorLeafSplit.leftLeafWidth(opening.width(), splitting));
  }

  public static boolean hasFloorUnderItsSwing(
      final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.swingOnlyPositions()) {
      if (pos.getY() == structure.origin().getY()
          && !world
              .getBlockState(pos.down())
              .isSideSolidFullSquare(world, pos.down(), Direction.UP)) {
        return false;
      }
    }
    return true;
  }

  public static BlockState stateFor(
      final BaseDoorBlock block, final DoorStructure structure, final int column, final int row) {
    final BlockState cell =
        block
            .getDefaultState()
            .with(DoorBlock.FACING, structure.facing())
            .with(DoorBlock.OPEN, false)
            .with(DoorBlock.POWERED, false)
            .with(DoorBlock.HINGE, structure.hingeForColumn(column))
            .with(DoorBlock.HALF, row == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER)
            .with(BaseDoorBlock.SEGMENT, DoorSegment.forRow(row, structure.height()))
            .with(BaseDoorBlock.COLUMN, structure.columnAt(column));
    return block.cellState(cell, structure, column, row);
  }
}
