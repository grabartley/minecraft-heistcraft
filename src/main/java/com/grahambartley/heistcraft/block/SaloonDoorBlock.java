package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.advancement.ModCriteria;
import com.grahambartley.heistcraft.block.entity.SaloonDoorBlockEntity;
import com.grahambartley.heistcraft.door.DoorInteractionContext;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.structure.DoorMotion;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class SaloonDoorBlock extends DoorBlock implements BlockEntityProvider {

  public static final EnumProperty<SaloonSwing> SWING = EnumProperty.of("swing", SaloonSwing.class);

  public static final int RETURN_TO_REST_TICKS = 40;
  public static final int LEAF_BOTTOM_EDGE = 5;
  public static final int LEAF_TOP_EDGE = 11;

  public static final MapCodec<SaloonDoorBlock> CODEC =
      DoorCodecs.of(createSettingsCodec(), SaloonDoorBlock::new);

  private static final int SETTLE_FLAGS = Block.NOTIFY_LISTENERS | Block.REDRAW_ON_MAIN_THREAD;
  private static final VoxelShape LOWER_LEAF =
      Block.createCuboidShape(0.0, LEAF_BOTTOM_EDGE, 0.0, 16.0, 16.0, 16.0);
  private static final VoxelShape UPPER_LEAF =
      Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, LEAF_TOP_EDGE, 16.0);

  private final DoorInteractionPipeline interactionPipeline;

  public SaloonDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.SALOON);
  }

  public SaloonDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings);
    this.interactionPipeline = interactionPipeline;
    setDefaultState(getDefaultState().with(SWING, SaloonSwing.RESTING));
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return state.get(HALF) == DoubleBlockHalf.LOWER ? new SaloonDoorBlockEntity(pos, state) : null;
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(SWING);
  }

  @Override
  public MapCodec<? extends SaloonDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public BlockState getPlacementState(final ItemPlacementContext context) {
    final BlockState placed = super.getPlacementState(context);
    return placed == null ? null : placed.with(SWING, swingMatching(placed.get(OPEN)));
  }

  private static SaloonSwing swingMatching(final boolean open) {
    return open ? SaloonSwing.FORWARD : SaloonSwing.RESTING;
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

  public static SaloonSwing nextSwingFor(
      final BlockState state, final BlockPos pos, final Entity pusher) {
    return state.get(SWING).isOpen() ? SaloonSwing.RESTING : swingAwayFrom(state, pos, pusher);
  }

  private static SaloonSwing swingAwayFrom(
      final BlockState state, final BlockPos pos, final Entity pusher) {
    return pusher == null
        ? SaloonSwing.FORWARD
        : SaloonSwing.awayFrom(state.get(FACING), pusher.getPos(), pos);
  }

  @Override
  public void setOpen(
      final Entity opener,
      final World world,
      final BlockState state,
      final BlockPos pos,
      final boolean open) {
    if (!state.isOf(this)) {
      return;
    }
    swingTo(
        world, pos, state, open ? swingAwayFrom(state, pos, opener) : SaloonSwing.RESTING, opener);
  }

  public void swingTo(
      final World world,
      final BlockPos pos,
      final BlockState state,
      final SaloonSwing swing,
      final Entity pusher) {
    if (state.get(SWING) == swing) {
      return;
    }
    final BlockPos lower = lowerHalf(pos, state);
    if (!world.isClient() && world.getBlockEntity(lower) instanceof SaloonDoorBlockEntity entity) {
      entity.swingTo(swing, world.getTime());
    }
    settle(world, pos, swing);
    settle(world, otherHalf(pos, state), swing);
    playSwingSound(world, pos, swing.isOpen(), pusher);
    world.emitGameEvent(pusher, swing.isOpen() ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    if (swing.isOpen()) {
      ModCriteria.DOOR_OPENED.trigger(pusher, DoorMotion.SWING);
    }
    if (world instanceof ServerWorld serverWorld) {
      armRest(serverWorld, lower, swing);
    }
  }

  private void armRest(final ServerWorld world, final BlockPos lower, final SaloonSwing swing) {
    if (swing.isOpen()) {
      SaloonRests.restAt(world, lower, world.getTime() + RETURN_TO_REST_TICKS);
      world.scheduleBlockTick(lower, this, SaloonRests.CHECK_TICKS);
    } else {
      SaloonRests.settled(world, lower);
    }
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    if (!state.get(SWING).isOpen() || state.get(POWERED)) {
      return;
    }
    final BlockPos lower = lowerHalf(pos, state);
    if (SaloonRests.isDue(world, lower)) {
      swingTo(world, pos, state, SaloonSwing.RESTING, null);
    } else {
      world.scheduleBlockTick(lower, this, SaloonRests.CHECK_TICKS);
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
    final boolean powered =
        world.isReceivingRedstonePower(pos)
            || world.isReceivingRedstonePower(otherHalf(pos, state));
    if (getDefaultState().isOf(sourceBlock) || powered == state.get(POWERED)) {
      return;
    }
    settlePower(world, pos, powered);
    settlePower(world, otherHalf(pos, state), powered);
    swingTo(
        world,
        pos,
        world.getBlockState(pos),
        powered ? SaloonSwing.FORWARD : SaloonSwing.RESTING,
        null);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return VoxelShapes.combine(
        super.getOutlineShape(state, world, pos, context),
        state.get(HALF) == DoubleBlockHalf.LOWER ? LOWER_LEAF : UPPER_LEAF,
        BooleanBiFunction.AND);
  }

  private void playSwingSound(
      final World world, final BlockPos pos, final boolean open, final Entity pusher) {
    final BlockSetType sounds = getBlockSetType();
    SoundPlayer.shared()
        .atBlockFor(
            world,
            pusher instanceof PlayerEntity player ? player : null,
            pos,
            SoundCue.block(
                open ? sounds.doorOpen() : sounds.doorClose(),
                1.0f,
                world.getRandom().nextFloat() * 0.1f + 0.9f));
  }

  private void settle(final World world, final BlockPos pos, final SaloonSwing swing) {
    final BlockState standing = world.getBlockState(pos);
    if (standing.isOf(this)) {
      world.setBlockState(
          pos, standing.with(SWING, swing).with(OPEN, swing.isOpen()), SETTLE_FLAGS);
    }
  }

  private void settlePower(final World world, final BlockPos pos, final boolean powered) {
    final BlockState standing = world.getBlockState(pos);
    if (standing.isOf(this)) {
      world.setBlockState(pos, standing.with(POWERED, powered), SETTLE_FLAGS);
    }
  }

  private static BlockPos otherHalf(final BlockPos pos, final BlockState state) {
    return state.get(HALF) == DoubleBlockHalf.LOWER ? pos.up() : pos.down();
  }

  private static BlockPos lowerHalf(final BlockPos pos, final BlockState state) {
    return state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
  }
}
