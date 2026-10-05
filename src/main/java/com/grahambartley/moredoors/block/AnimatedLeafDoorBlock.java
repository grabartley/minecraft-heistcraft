package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.structure.AnimatedLeafToggle;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructures;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public abstract class AnimatedLeafDoorBlock extends BaseDoorBlock
    implements BlockEntityProvider, AnimatedLeafDoor {

  protected AnimatedLeafDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(MOVING, false));
  }

  public abstract boolean isController(BlockState state);

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(MOVING);
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return isController(state) ? new AnimatedLeafBlockEntity(pos, state) : null;
  }

  @Override
  public void onStructurePlaced(final ServerWorld world, final DoorStructure structure) {
    if (world.getBlockEntity(structure.origin()) instanceof AnimatedLeafBlockEntity entity) {
      entity.install(structure);
    }
  }

  @Override
  public boolean setStructureOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    return AnimatedLeafToggle.setOpen(world, structure, open, opener);
  }

  @Override
  public boolean reportsItsOwnRefusals() {
    return true;
  }

  @Override
  public void setOpen(
      final Entity entity,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open) {
    if (world instanceof ServerWorld serverWorld) {
      DoorStructures.at(serverWorld, pos)
          .ifPresent(structure -> setStructureOpen(serverWorld, structure, open, entity));
    }
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    final boolean settled =
        DoorStructures.at(world, pos)
            .map(structure -> AnimatedLeafToggle.settle(world, structure))
            .orElse(true);
    if (settled) {
      super.scheduledTick(world.getBlockState(pos), world, pos, random);
    }
  }
}
