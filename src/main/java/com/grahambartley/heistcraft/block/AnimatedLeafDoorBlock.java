package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.animation.MotionClip;
import com.grahambartley.heistcraft.animation.MotionClips;
import com.grahambartley.heistcraft.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.structure.AnimatedLeafToggle;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class AnimatedLeafDoorBlock extends BaseDoorBlock
    implements BlockEntityProvider, AnimatedLeafDoor {

  public static final MapCodec<AnimatedLeafDoorBlock> CODEC =
      DoorCodecs.of(createSettingsCodec(), AnimatedLeafDoorBlock::new);

  public AnimatedLeafDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public AnimatedLeafDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(MOVING, false));
  }

  @Override
  public MapCodec<? extends AnimatedLeafDoorBlock> getCodec() {
    return CODEC;
  }

  public boolean isController(final BlockState state) {
    final DoorColumn column = state.get(COLUMN);
    return state.get(SEGMENT) == DoorSegment.BOTTOM
        && (column == DoorColumn.ONLY || column == DoorColumn.FIRST);
  }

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
  protected final VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    if (!state.get(MOVING)) {
      return restingShape(state, world, pos, context);
    }
    return VoxelShapes.union(
        restingShape(state.with(OPEN, false), world, pos, context),
        restingShape(state.with(OPEN, true), world, pos, context));
  }

  protected VoxelShape restingShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return super.getOutlineShape(state, world, pos, context);
  }

  @Override
  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    return super.keptThroughNeighborUpdate(world, pos, updated, own).with(MOVING, own.get(MOVING));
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
  public Optional<RefusalReason> refusalToHeadFor(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    return !open || DoorStructureToggle.hasRoomToSwing(world, structure)
        ? Optional.empty()
        : Optional.of(RefusalReason.NO_ROOM_TO_SWING);
  }

  @Override
  public boolean isHeldByItsLock(final boolean open) {
    return open;
  }

  @Override
  public Optional<SoundCue> landing(final boolean open) {
    return Optional.empty();
  }

  @Override
  public MotionClip clip() {
    return MotionClips.of(this);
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
