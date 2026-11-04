package com.grahambartley.moredoors.hatch;

import com.grahambartley.moredoors.animation.DoorTravelTime;
import com.grahambartley.moredoors.animation.MotionClips;
import com.grahambartley.moredoors.block.AnimatedLeafDoor;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.DoorColumn;
import com.grahambartley.moredoors.block.OneBurstOneToggle;
import com.grahambartley.moredoors.door.SilentDoors;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.lock.BuiltInLocks;
import com.grahambartley.moredoors.lock.LockAnchor;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.structure.AnimatedLeafToggle;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructureDismantler;
import com.grahambartley.moredoors.structure.DoorStructureEdits;
import com.grahambartley.moredoors.structure.DoorStructureRedstone;
import com.grahambartley.moredoors.structure.DoorStructureToggle;
import com.grahambartley.moredoors.structure.DoorStructures;
import com.grahambartley.moredoors.structure.LeafBand;
import com.grahambartley.moredoors.structure.LeafSweeps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.explosion.Explosion;

public class HatchBlock extends Block implements BlockEntityProvider, AnimatedLeafDoor {

  public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
  public static final BooleanProperty OPEN = Properties.OPEN;
  public static final BooleanProperty POWERED = Properties.POWERED;
  public static final EnumProperty<DoorColumn> COLUMN = BaseDoorBlock.COLUMN;
  public static final EnumProperty<DoorColumn> ROW = EnumProperty.of("row", DoorColumn.class);
  public static final EnumProperty<HatchPart> PART = EnumProperty.of("part", HatchPart.class);

  public static final MapCodec<HatchBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(HatchBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, HatchBlock::new));

  public static final float HEAVY_PITCH = 0.8f;

  private final BlockSetType blockSetType;

  public HatchBlock(final BlockSetType blockSetType, final Settings settings) {
    super(settings.sounds(blockSetType.soundType()));
    this.blockSetType = blockSetType;
    setDefaultState(
        getDefaultState()
            .with(FACING, Direction.NORTH)
            .with(OPEN, false)
            .with(POWERED, false)
            .with(MOVING, false)
            .with(COLUMN, DoorColumn.ONLY)
            .with(ROW, DoorColumn.ONLY)
            .with(PART, HatchPart.LEAF));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING, OPEN, POWERED, MOVING, COLUMN, ROW, PART);
  }

  @Override
  public MapCodec<? extends HatchBlock> getCodec() {
    return CODEC;
  }

  @Override
  public BlockSetType getBlockSetType() {
    return blockSetType;
  }

  @Override
  public int swingTicksIn(
      final ServerWorld world, final DoorStructure structure, final LeafBand band) {
    return DoorTravelTime.ticks(MotionClips.of(this), structure.leafWidth(0), band.rows());
  }

  @Override
  public BlockState closedCell(final DoorStructure structure, final int column, final int row) {
    final int leaf = structure.leafOf(column);
    final int localRow = leaf == 0 ? row : structure.height() - 1 - row;
    return getDefaultState()
        .with(FACING, leaf == 0 ? structure.facing() : structure.facing().getOpposite())
        .with(COLUMN, structure.columnAt(column))
        .with(ROW, DoorColumn.forColumn(localRow, structure.height()))
        .with(PART, partOf(structure, column, row));
  }

  private static HatchPart partOf(final DoorStructure structure, final int column, final int row) {
    if (column == 0 && row == 0) {
      return HatchPart.CONTROLLER;
    }
    return structure.keepsClosedCell(column, row) ? HatchPart.HINGE : HatchPart.LEAF;
  }

  @Override
  public BlockState swungCell(final BlockState cell) {
    return cell.with(OPEN, true).with(PART, HatchPart.LEAF);
  }

  @Override
  public void onStructurePlaced(final ServerWorld world, final DoorStructure structure) {
    if (world.getBlockEntity(structure.origin()) instanceof HatchBlockEntity entity) {
      entity.install(structure);
    }
  }

  @Override
  public void onCellsArranged(final ServerWorld world, final DoorStructure structure) {}

  @Override
  public void onHeading(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    if (open && !SilentDoors.isSilent(this)) {
      SoundPlayer.shared()
          .atBlock(
              world,
              structure.origin(),
              SoundCue.block(blockSetType.doorOpen(), 1.0f, HEAVY_PITCH));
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
    if (open) {
      return DoorStructureToggle.hasRoomToSwing(world, structure)
          ? Optional.empty()
          : Optional.of(RefusalReason.NO_ROOM_TO_SWING);
    }
    if (!DoorStructureToggle.isDoorwayClear(world, structure)) {
      return Optional.of(RefusalReason.DOORWAY_OBSTRUCTED);
    }
    return LeafSweeps.isClear(world, LeafSweeps.doorway(structure))
        ? Optional.empty()
        : Optional.of(RefusalReason.SOMEONE_IN_THE_WAY);
  }

  @Override
  public boolean isHeldByItsLock(final boolean open) {
    return open;
  }

  @Override
  public Optional<SoundCue> landing(final boolean open) {
    return open
        ? Optional.empty()
        : Optional.of(SoundCue.block(blockSetType.doorClose(), 1.0f, HEAVY_PITCH));
  }

  @Override
  public Optional<SoundCue> travelAt(final double progress) {
    return Optional.of(SoundCue.block(blockSetType.doorOpen(), 1.0f, HEAVY_PITCH));
  }

  @Override
  public int travelEveryTicks() {
    return 0;
  }

  @Override
  public boolean soundsItsOwnMovement() {
    return true;
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return state.get(PART) == HatchPart.CONTROLLER ? new HatchBlockEntity(pos, state) : null;
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return shapeOf(state);
  }

  @Override
  protected VoxelShape getCollisionShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return shapeOf(state);
  }

  private static VoxelShape shapeOf(final BlockState state) {
    final Direction columns = state.get(FACING);
    if (!state.get(PART).staysInTheFloor()) {
      return state.get(OPEN) ? HatchShapes.standing(columns) : HatchShapes.shut();
    }
    if (state.get(MOVING)) {
      return HatchShapes.moving(columns);
    }
    return state.get(OPEN) ? HatchShapes.rail(columns) : HatchShapes.shut();
  }

  @Override
  protected boolean canPathfindThrough(final BlockState state, final NavigationType type) {
    return type != NavigationType.WATER && state.get(OPEN);
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    if (!blockSetType.canOpenByHand()) {
      return ActionResult.PASS;
    }
    if (!(world instanceof ServerWorld server)) {
      return ActionResult.SUCCESS;
    }
    return DoorStructures.at(server, pos)
        .map(
            structure -> {
              DoorStructureToggle.setOpen(
                  server, structure, !DoorStructureToggle.isOpen(server, structure), player);
              return ActionResult.SUCCESS;
            })
        .orElse(ActionResult.PASS);
  }

  @Override
  protected void onExploded(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final Explosion explosion,
      final BiConsumer<ItemStack, BlockPos> stackMerger) {
    if (explosion.getDestructionType() == Explosion.DestructionType.TRIGGER_BLOCK
        && world instanceof ServerWorld server
        && blockSetType.canOpenByWindCharge()
        && !state.get(POWERED)) {
      OneBurstOneToggle.during(explosion, () -> toggleOnce(server, pos));
    }
    super.onExploded(state, world, pos, explosion, stackMerger);
  }

  private static void toggleOnce(final ServerWorld world, final BlockPos pos) {
    DoorStructures.at(world, pos)
        .filter(structure -> OneBurstOneToggle.claims(structure.origin()))
        .ifPresent(structure -> DoorStructureToggle.flip(world, structure, null));
  }

  @Override
  public ItemStack droppedStack(final BlockView world, final BlockPos pos, final BlockState state) {
    return new ItemStack(asItem());
  }

  @Override
  public ItemStack getPickStack(final WorldView world, final BlockPos pos, final BlockState state) {
    return droppedStack(world, pos, state);
  }

  @Override
  public BlockState onBreak(
      final World world, final BlockPos pos, final BlockState state, final PlayerEntity player) {
    if (world instanceof ServerWorld server && !DoorStructureEdits.inProgress()) {
      final boolean harvested = !player.isCreative() && player.canHarvest(state);
      final Optional<DoorStructure> structure = DoorStructures.at(server, pos);
      if (structure.isPresent()) {
        spawnBreakParticles(world, player, pos, state);
        world.emitGameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        DoorStructureDismantler.shared().dismantle(server, structure.get(), harvested);
        return state;
      }
      if (harvested) {
        Block.dropStack(
            server,
            pos,
            BuiltInLocks.keptOnDrop(
                server,
                LockAnchor.of(server, pos).orElse(pos),
                this,
                droppedStack(world, pos, state)));
      }
    }
    return super.onBreak(world, pos, state, player);
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    final Optional<DoorStructure> found = DoorStructures.at(world, pos);
    if (found.isEmpty() || !AnimatedLeafToggle.settle(world, found.get())) {
      return;
    }
    final DoorStructure structure = found.get();
    DoorStructureRedstone.applyPower(world, structure);
    if (!DoorStructureToggle.isOpen(world, structure)) {
      return;
    }
    if (!blockSetType.canOpenByHand()
        && !DoorStructureRedstone.isAnyPartPowered(world, structure)) {
      DoorStructureToggle.setOpen(world, structure, false, null);
    }
    world.scheduleBlockTick(pos, this, DoorStructureToggle.POWER_RECHECK_TICKS);
  }

  @Override
  protected void neighborUpdate(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final Block sourceBlock,
      final BlockPos sourcePos,
      final boolean notify) {
    if (world instanceof ServerWorld server) {
      DoorStructures.at(server, pos)
          .ifPresent(structure -> DoorStructureRedstone.applyPower(server, structure));
    }
  }
}
