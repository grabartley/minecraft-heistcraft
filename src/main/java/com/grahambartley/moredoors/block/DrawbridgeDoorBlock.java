package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.structure.AnimatedLeafToggle;
import com.grahambartley.moredoors.structure.DoorMotion;
import com.grahambartley.moredoors.structure.DoorStructure;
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
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class DrawbridgeDoorBlock extends BaseDoorBlock
    implements BlockEntityProvider, AnimatedLeafDoor {

  public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
  public static final double THICKNESS = 3.0 / 16.0;
  public static final float LANDING_PITCH = 0.7f;

  private static final VoxelShape DECK = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, THICKNESS, 1.0);

  public static final MapCodec<DrawbridgeDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, DrawbridgeDoorBlock::new));

  public DrawbridgeDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public DrawbridgeDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(MOVING, false).with(WATERLOGGED, false));
  }

  public static boolean isController(final BlockState state) {
    final DoorColumn column = state.get(COLUMN);
    return state.get(SEGMENT) == DoorSegment.BOTTOM
        && (column == DoorColumn.ONLY || column == DoorColumn.FIRST);
  }

  public static VoxelShape panelShape(final Direction facing) {
    return switch (facing) {
      case NORTH -> VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, 1.0, THICKNESS);
      case SOUTH -> VoxelShapes.cuboid(0.0, 0.0, 1.0 - THICKNESS, 1.0, 1.0, 1.0);
      case WEST -> VoxelShapes.cuboid(0.0, 0.0, 0.0, THICKNESS, 1.0, 1.0);
      case EAST -> VoxelShapes.cuboid(1.0 - THICKNESS, 0.0, 0.0, 1.0, 1.0, 1.0);
      default -> throw new IllegalArgumentException("A drawbridge cannot face " + facing);
    };
  }

  public static VoxelShape deckShape() {
    return DECK;
  }

  public static boolean isSpaceToLowerInto(final BlockView world, final BlockPos pos) {
    final BlockState state = world.getBlockState(pos);
    return state.isAir() || state.isOf(Blocks.WATER);
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(MOVING, WATERLOGGED);
  }

  @Override
  public MapCodec<? extends DrawbridgeDoorBlock> getCodec() {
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
    final VoxelShape panel = panelShape(state.get(FACING));
    if (state.get(MOVING)) {
      return VoxelShapes.union(panel, DECK);
    }
    return state.get(OPEN) ? DECK : panel;
  }

  @Override
  protected FluidState getFluidState(final BlockState state) {
    return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
  }

  @Override
  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    if (own.get(WATERLOGGED)) {
      world.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
    }
    return super.keptThroughNeighborUpdate(world, pos, updated, own)
        .with(MOVING, own.get(MOVING))
        .with(WATERLOGGED, own.get(WATERLOGGED))
        .with(OPEN, own.get(OPEN));
  }

  @Override
  public BlockState placedAt(final ServerWorld world, final BlockPos pos, final BlockState cell) {
    final FluidState fluid = world.getFluidState(pos);
    return cell.with(WATERLOGGED, cell.get(OPEN) && fluid.isStill() && fluid.isOf(Fluids.WATER));
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return isController(state) ? new AnimatedLeafBlockEntity(pos, state) : null;
  }

  @Override
  public DoorStructure planStructure(
      final ServerWorld world,
      final Opening opening,
      final boolean splitting,
      final BlockPos clicked) {
    return new DoorStructure(
        opening.origin(),
        opening.facing(),
        opening.width(),
        opening.height(),
        opening.width(),
        DoorMotion.LOWER);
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
  public Optional<RefusalReason> refusalToHeadFor(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    if (open) {
      for (final BlockPos pos : structure.swingOnlyPositions()) {
        if (!isSpaceToLowerInto(world, pos)) {
          return Optional.of(RefusalReason.NO_SPACE_TO_LOWER);
        }
      }
      return LeafSweeps.isClear(world, LeafSweeps.lowering(structure))
          ? Optional.empty()
          : Optional.of(RefusalReason.SOMEONE_IN_THE_WAY);
    }
    return LeafSweeps.isClear(world, LeafSweeps.doorway(structure))
        ? Optional.empty()
        : Optional.of(RefusalReason.SOMEONE_IN_THE_WAY);
  }

  @Override
  public boolean isHeldByItsLock(final boolean open) {
    return true;
  }

  @Override
  public Optional<SoundCue> landing(final boolean open) {
    return Optional.of(
        SoundCue.block(
            open ? SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR : SoundEvents.BLOCK_CHAIN_PLACE,
            1.0f,
            LANDING_PITCH));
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
