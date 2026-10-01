package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.SlidingDoorLayout;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public abstract class PartingDoorBlock extends SlidingDoorBlock {

  public static final BooleanProperty MIDDLE = BooleanProperty.of("middle");

  public static final int EDGE_BAND_COVER = 1;
  public static final int MIDDLE_BAND_COVER = 2;

  protected PartingDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(MIDDLE, false));
  }

  public static boolean isOpenBand(final BlockState state) {
    return state.get(OPEN)
        && state.get(COVER) <= (state.get(MIDDLE) ? MIDDLE_BAND_COVER : EDGE_BAND_COVER);
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(MIDDLE);
  }

  @Override
  public VoxelShape panelShape(final BlockState state) {
    return state.get(MIDDLE)
        ? SlidingPanelShapes.middleShapeFor(state.get(FACING), state.get(COVER))
        : super.panelShape(state);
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
  public BlockState cellState(
      final BlockState state, final DoorStructure structure, final int column, final int row) {
    return super.cellState(state, structure, column, row)
        .with(MIDDLE, structure.isMiddleColumn(column));
  }

  @Override
  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    return super.keptThroughNeighborUpdate(world, pos, updated, own).with(MIDDLE, own.get(MIDDLE));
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
