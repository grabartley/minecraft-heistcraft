package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.frame.DoorOrientation;
import com.grahambartley.heistcraft.frame.Opening;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.SlidingDoorLayout;
import com.grahambartley.heistcraft.structure.SlidingPanel;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public abstract class PartingDoorBlock extends SlidingDoorBlock {

  public static final int EDGE_BAND_COVER = 1;
  public static final int ONLY_CELL_BAND_COVER = 2;
  public static final int LONGEST_SCAN = 64;

  protected PartingDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings.dynamicBounds(), interactionPipeline);
  }

  public static boolean isOpenBand(final BlockState state) {
    return state.get(OPEN)
        && state.get(COVER)
            <= (state.get(COLUMN) == DoorColumn.ONLY ? ONLY_CELL_BAND_COVER : EDGE_BAND_COVER);
  }

  public boolean isMiddle(final BlockView world, final BlockPos pos, final BlockState state) {
    final DoorColumn column = state.get(COLUMN);
    if (column == DoorColumn.ONLY) {
      return true;
    }
    if (column != DoorColumn.INNER) {
      return false;
    }
    final Direction width = DoorOrientation.widthDirection(state.get(FACING));
    final int towardFirst = stepsToEdge(world, pos, state, width.getOpposite());
    return towardFirst > 0 && towardFirst == stepsToEdge(world, pos, state, width);
  }

  private int stepsToEdge(
      final BlockView world, final BlockPos pos, final BlockState state, final Direction toward) {
    BlockPos cursor = pos;
    for (int steps = 1; steps <= LONGEST_SCAN; steps++) {
      cursor = cursor.offset(toward);
      final BlockState next = world.getBlockState(cursor);
      if (!next.isOf(this) || next.get(FACING) != state.get(FACING)) {
        return -1;
      }
      if (next.get(COLUMN) != DoorColumn.INNER) {
        return steps;
      }
    }
    return -1;
  }

  @Override
  public VoxelShape panelShape(final BlockView world, final BlockPos pos, final BlockState state) {
    final int cover = state.get(COVER);
    final boolean partlyCovered = cover > 0 && cover < SlidingPanel.FULL_COVER;
    return partlyCovered && isMiddle(world, pos, state)
        ? SlidingPanelShapes.middleShapeFor(state.get(FACING), cover)
        : super.panelShape(world, pos, state);
  }

  @Override
  protected VoxelShape getCollisionShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return isOpenBand(state)
        ? VoxelShapes.empty()
        : super.getCollisionShape(state, world, pos, context);
  }

  @Override
  public DoorStructure planStructure(
      final ServerWorld world,
      final Opening opening,
      final boolean splitting,
      final BlockPos clicked) {
    return SlidingDoorLayout.structureFor(opening, DoorMotion.PART);
  }
}
