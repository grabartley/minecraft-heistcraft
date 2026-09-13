package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.DoorSegment;
import com.grahambartley.moredoors.frame.Opening;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorStructurePlacer {

  private DoorStructurePlacer() {}

  public static Optional<DoorStructure> place(
      final ServerWorld world,
      final BaseDoorBlock block,
      final Opening opening,
      final boolean splitting) {
    final int leftLeafWidth = DoorLeafSplit.leftLeafWidth(opening.width(), splitting);
    final DoorStructure structure =
        new DoorStructure(
            opening.origin(), opening.facing(), opening.width(), opening.height(), leftLeafWidth);

    final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();
    for (final BlockPos pos : structure.reservedPositions()) {
      final BlockState existing = world.getBlockState(pos);
      if (!existing.isReplaceable()) {
        return Optional.empty();
      }
      previous.put(pos, existing);
    }
    if (!hasFloorUnderItsSwing(world, structure)) {
      return Optional.empty();
    }

    try {
      for (int column = 0; column < structure.width(); column++) {
        for (int row = 0; row < structure.height(); row++) {
          final BlockPos pos = structure.posAt(column, row);
          world.setBlockState(pos, stateFor(block, structure, column, row), Block.NOTIFY_ALL);
        }
      }
    } catch (RuntimeException failure) {
      previous.forEach((pos, state) -> world.setBlockState(pos, state, Block.NOTIFY_ALL));
      throw failure;
    }

    DoorStructures.attach(world, structure);
    return Optional.of(structure);
  }

  public static boolean hasFloorUnderItsSwing(
      final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.swingOnlyPositions()) {
      if (pos.getY() == structure.origin().getY()
          && !world
              .getBlockState(pos.down())
              .isSideSolidFullSquare(world, pos.down(), net.minecraft.util.math.Direction.UP)) {
        return false;
      }
    }
    return true;
  }

  public static BlockState stateFor(
      final BaseDoorBlock block, final DoorStructure structure, final int column, final int row) {
    return block
        .getDefaultState()
        .with(DoorBlock.FACING, structure.facing())
        .with(DoorBlock.OPEN, false)
        .with(DoorBlock.POWERED, false)
        .with(DoorBlock.HINGE, structure.hingeForColumn(column))
        .with(DoorBlock.HALF, row == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER)
        .with(BaseDoorBlock.SEGMENT, DoorSegment.forRow(row, structure.height()))
        .with(BaseDoorBlock.COLUMN, structure.columnAt(column));
  }
}
