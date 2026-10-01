package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.PanelSounds;
import com.grahambartley.moredoors.structure.SlidingDoorLayout;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public abstract class RisingDoorBlock extends SlidingDoorBlock {

  public static final int STOWED_BAND_COVER = 1;

  protected RisingDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  public abstract boolean hasFixedHead();

  public abstract PanelSounds panelSounds();

  public static boolean isStowedBand(final BlockState state) {
    return state.get(OPEN)
        && state.get(SEGMENT) == DoorSegment.TOP
        && state.get(COVER) == STOWED_BAND_COVER;
  }

  @Override
  protected VoxelShape getCollisionShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return isStowedBand(state)
        ? VoxelShapes.empty()
        : super.getCollisionShape(state, world, pos, context);
  }

  @Override
  public Direction pocketOf(final BlockState state) {
    return Direction.UP;
  }

  @Override
  public DoorStructure planStructure(
      final ServerWorld world,
      final Opening opening,
      final boolean splitting,
      final BlockPos clicked) {
    return SlidingDoorLayout.structureFor(opening, DoorMotion.RISE);
  }
}
