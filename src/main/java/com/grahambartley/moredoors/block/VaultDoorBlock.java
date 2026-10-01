package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.structure.AnimatedLeafToggle;
import com.grahambartley.moredoors.structure.DoorHinges;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import com.grahambartley.moredoors.structure.LeafSweeps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class VaultDoorBlock extends BaseDoorBlock implements BlockEntityProvider, AnimatedLeafDoor {

  public static final MapCodec<VaultDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, VaultDoorBlock::new));

  public static final float LANDING_PITCH = 0.6f;

  public VaultDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public VaultDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(MOVING, false));
  }

  public static boolean isController(final BlockState state) {
    final DoorColumn column = state.get(COLUMN);
    return state.get(SEGMENT) == DoorSegment.BOTTOM
        && (column == DoorColumn.ONLY || column == DoorColumn.FIRST)
        && state.get(HINGE) == DoorHinges.hingedAtFirstColumn(state.get(FACING));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(MOVING);
  }

  @Override
  public MapCodec<? extends VaultDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    if (!state.get(MOVING)) {
      return super.getOutlineShape(state, world, pos, context);
    }
    return VoxelShapes.union(
        super.getOutlineShape(state.with(OPEN, false), world, pos, context),
        super.getOutlineShape(state.with(OPEN, true), world, pos, context));
  }

  @Override
  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    return super.keptThroughNeighborUpdate(world, pos, updated, own).with(MOVING, own.get(MOVING));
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
  public Optional<RefusalReason> refusalToHeadFor(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    final boolean roomy =
        open
            ? DoorStructureToggle.hasRoomToSwing(world, structure)
            : DoorStructureToggle.isDoorwayClear(world, structure);
    if (!roomy) {
      return Optional.of(open ? RefusalReason.NO_ROOM_TO_SWING : RefusalReason.DOORWAY_OBSTRUCTED);
    }
    final int leaves = structure.isDouble() ? 2 : 1;
    for (int leaf = 0; leaf < leaves; leaf++) {
      if (!LeafSweeps.isClear(world, LeafSweeps.swing(structure, leaf))) {
        return Optional.of(RefusalReason.SOMEONE_IN_THE_WAY);
      }
    }
    return Optional.empty();
  }

  @Override
  public boolean isHeldByItsLock(final boolean open) {
    return open;
  }

  @Override
  public Optional<SoundCue> landing(final boolean open) {
    return open
        ? Optional.empty()
        : Optional.of(SoundCue.block(SoundEvents.BLOCK_IRON_DOOR_CLOSE, 1.0f, LANDING_PITCH));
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
          .ifPresent(structure -> AnimatedLeafToggle.setOpen(serverWorld, structure, open, entity));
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
