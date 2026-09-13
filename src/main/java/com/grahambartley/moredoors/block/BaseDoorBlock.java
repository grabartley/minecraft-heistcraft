package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.door.DoorInteractionContext;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureDismantler;
import com.grahambartley.moredoors.structure.DoorStructureEdits;
import com.grahambartley.moredoors.structure.DoorStructureRedstone;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.event.GameEvent;

public class BaseDoorBlock extends DoorBlock {

  public static final EnumProperty<DoorSegment> SEGMENT =
      EnumProperty.of("segment", DoorSegment.class);

  public static final EnumProperty<DoorColumn> COLUMN = EnumProperty.of("column", DoorColumn.class);

  public static final MapCodec<BaseDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, BaseDoorBlock::new));

  private final DoorInteractionPipeline interactionPipeline;

  public BaseDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public BaseDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings);
    this.interactionPipeline = interactionPipeline;
    setDefaultState(
        getDefaultState().with(SEGMENT, DoorSegment.BOTTOM).with(COLUMN, DoorColumn.ONLY));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(SEGMENT);
    builder.add(COLUMN);
  }

  @Override
  public MapCodec<? extends BaseDoorBlock> getCodec() {
    return CODEC;
  }

  public DoorInteractionPipeline getInteractionPipeline() {
    return interactionPipeline;
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    return interactionPipeline.resolve(new DoorInteractionContext(world, pos, state, player, hit));
  }

  private static boolean isStackedSegment(
      final BlockState state, final WorldView world, final BlockPos pos) {
    final DoorSegment segment = state.get(SEGMENT);
    if (segment == DoorSegment.MIDDLE) {
      return true;
    }
    if (segment == DoorSegment.TOP) {
      final BlockState below = world.getBlockState(pos.down());
      return below.isOf(state.getBlock()) && below.get(SEGMENT) == DoorSegment.MIDDLE;
    }
    final BlockState above = world.getBlockState(pos.up());
    return above.isOf(state.getBlock()) && above.get(SEGMENT) == DoorSegment.MIDDLE;
  }

  private static boolean losesItsFooting(final BlockState state, final Direction direction) {
    return direction == Direction.DOWN && state.get(SEGMENT) == DoorSegment.BOTTOM;
  }

  @Override
  protected BlockState getStateForNeighborUpdate(
      final BlockState state,
      final Direction direction,
      final BlockState neighborState,
      final WorldAccess world,
      final BlockPos pos,
      final BlockPos neighborPos) {
    if (direction.getAxis() == Direction.Axis.Y
        && isStackedSegment(state, world, pos)
        && !losesItsFooting(state, direction)) {
      return state;
    }
    final BlockState updated =
        super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    return updated.isOf(this)
        ? updated.with(SEGMENT, state.get(SEGMENT)).with(COLUMN, state.get(COLUMN))
        : updated;
  }

  @Override
  protected boolean canPlaceAt(final BlockState state, final WorldView world, final BlockPos pos) {
    if (state.get(SEGMENT) == DoorSegment.BOTTOM) {
      return super.canPlaceAt(state, world, pos);
    }
    return isStackedSegment(state, world, pos)
        ? world.getBlockState(pos.down()).isOf(state.getBlock())
        : super.canPlaceAt(state, world, pos);
  }

  @Override
  public BlockState onBreak(
      final World world, final BlockPos pos, final BlockState state, final PlayerEntity player) {
    if (world instanceof ServerWorld serverWorld && !DoorStructureEdits.inProgress()) {
      final boolean harvested = !player.isCreative() && player.canHarvest(state);
      final Optional<DoorStructure> structure = DoorStructures.at(serverWorld, pos);
      if (structure.isPresent()) {
        spawnBreakParticles(world, player, pos, state);
        world.emitGameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        DoorStructureDismantler.shared().dismantle(serverWorld, structure.get(), harvested);
        return state;
      }
      if (harvested) {
        Block.dropStack(serverWorld, pos, new ItemStack(asItem()));
      }
    }
    return super.onBreak(world, pos, state, player);
  }

  @Override
  protected void scheduledTick(
      final BlockState state,
      final ServerWorld world,
      final BlockPos pos,
      final net.minecraft.util.math.random.Random random) {
    final Optional<DoorStructure> structure = DoorStructures.at(world, pos);
    if (structure.isEmpty()) {
      return;
    }
    DoorStructureRedstone.applyPower(world, structure.get());
    if (DoorStructureToggle.isOpen(world, structure.get())) {
      world.scheduleBlockTick(pos, this, DoorStructureToggle.POWER_RECHECK_TICKS);
    }
  }

  @Override
  protected void neighborUpdate(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final Block sourceBlock,
      final BlockPos sourcePos,
      final boolean notify) {
    if (world instanceof ServerWorld serverWorld) {
      final Optional<DoorStructure> structure = DoorStructures.at(serverWorld, pos);
      if (structure.isPresent()) {
        DoorStructureRedstone.applyPower(serverWorld, structure.get());
        return;
      }
    }
    super.neighborUpdate(state, world, pos, sourceBlock, sourcePos, notify);
  }
}
