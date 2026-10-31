package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.door.DoorInteractionContext;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.lock.BuiltInLocks;
import com.grahambartley.moredoors.lock.LockAnchor;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureDismantler;
import com.grahambartley.moredoors.structure.DoorStructureEdits;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.DoorStructureRedstone;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.explosion.Explosion;

public class BaseDoorBlock extends DoorBlock implements StructureBlock {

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

  public DoorStructure planStructure(
      final ServerWorld world,
      final Opening opening,
      final boolean splitting,
      final BlockPos clicked) {
    return DoorStructurePlacer.structureFor(opening, splitting);
  }

  @Override
  public BlockState closedCell(final DoorStructure structure, final int column, final int row) {
    return DoorStructurePlacer.stateFor(this, structure, column, row);
  }

  @Override
  public void onStructurePlaced(final ServerWorld world, final DoorStructure structure) {}

  public void applyItem(
      final ServerWorld world, final DoorStructure structure, final ItemStack stack) {}

  @Override
  public void onCellsArranged(final ServerWorld world, final DoorStructure structure) {}

  @Override
  public void onHeading(
      final ServerWorld world, final DoorStructure structure, final boolean open) {}

  @Override
  public ItemStack droppedStack(final BlockView world, final BlockPos pos, final BlockState state) {
    return new ItemStack(asItem());
  }

  public BlockState cellState(
      final BlockState state, final DoorStructure structure, final int column, final int row) {
    return state;
  }

  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    return updated.with(SEGMENT, own.get(SEGMENT)).with(COLUMN, own.get(COLUMN));
  }

  @Override
  public ItemStack getPickStack(final WorldView world, final BlockPos pos, final BlockState state) {
    return droppedStack(world, pos, state);
  }

  @Override
  public boolean setStructureOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    return DoorStructureToggle.swing(world, structure, open, opener);
  }

  @Override
  public void setOpen(
      final Entity entity,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open) {
    if (world instanceof ServerWorld serverWorld) {
      final Optional<DoorStructure> structure = DoorStructures.at(serverWorld, pos);
      if (structure.isPresent()) {
        if (OneBurstOneToggle.claims(structure.get().origin())) {
          setStructureOpen(serverWorld, structure.get(), open, entity);
        }
        return;
      }
    }
    super.setOpen(entity, world, state, pos, open);
  }

  @Override
  protected void onExploded(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final Explosion explosion,
      final BiConsumer<ItemStack, BlockPos> stackMerger) {
    OneBurstOneToggle.during(
        explosion, () -> super.onExploded(state, world, pos, explosion, stackMerger));
  }

  public Optional<RefusalReason> refusalUnder(final MoreDoorsConfig config) {
    return Optional.empty();
  }

  public boolean reportsItsOwnRefusals() {
    return false;
  }

  @Override
  public boolean soundsItsOwnMovement() {
    return false;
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

  private static boolean losesItsFooting(final BlockState state, final Direction direction) {
    return direction == Direction.DOWN && state.get(HALF) == DoubleBlockHalf.LOWER;
  }

  @Override
  protected BlockState getStateForNeighborUpdate(
      final BlockState state,
      final Direction direction,
      final BlockState neighborState,
      final WorldAccess world,
      final BlockPos pos,
      final BlockPos neighborPos) {
    final BlockState updated =
        super.getStateForNeighborUpdate(state, direction, neighborState, world, pos, neighborPos);
    if (updated.isOf(this)) {
      return keptThroughNeighborUpdate(world, pos, updated, state);
    }
    return losesItsFooting(state, direction) && !state.canPlaceAt(world, pos)
        ? Blocks.AIR.getDefaultState()
        : state;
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
        Block.dropStack(
            serverWorld,
            pos,
            BuiltInLocks.keptOnDrop(
                serverWorld,
                LockAnchor.of(serverWorld, pos).orElse(pos),
                this,
                droppedStack(world, pos, state)));
      }
    }
    return super.onBreak(world, pos, state, player);
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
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
