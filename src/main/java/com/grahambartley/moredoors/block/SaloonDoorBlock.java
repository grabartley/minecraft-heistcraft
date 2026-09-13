package com.grahambartley.moredoors.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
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

public class SaloonDoorBlock extends DoorBlock {

  public static final EnumProperty<SaloonSwing> SWING = EnumProperty.of("swing", SaloonSwing.class);

  public static final int RETURN_TO_REST_TICKS = 40;
  public static final int LEAF_BOTTOM_EDGE = 5;
  public static final int LEAF_TOP_EDGE = 11;

  public static final MapCodec<SaloonDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, SaloonDoorBlock::new));

  private static final VoxelShape LOWER_LEAF =
      Block.createCuboidShape(0.0, LEAF_BOTTOM_EDGE, 0.0, 16.0, 16.0, 16.0);
  private static final VoxelShape UPPER_LEAF =
      Block.createCuboidShape(0.0, 0.0, 0.0, 16.0, LEAF_TOP_EDGE, 16.0);

  public SaloonDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    super(blockSetType, settings);
    setDefaultState(getDefaultState().with(SWING, SaloonSwing.RESTING));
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
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    if (!DoorBlock.canOpenByHand(state)) {
      return ActionResult.PASS;
    }
    swingTo(world, pos, state, nextSwingFor(state, pos, player), player);
    return ActionResult.SUCCESS;
  }

  public static SaloonSwing nextSwingFor(
      final BlockState state, final BlockPos pos, final PlayerEntity pusher) {
    if (state.get(SWING).isOpen()) {
      return SaloonSwing.RESTING;
    }
    return pusher == null
        ? SaloonSwing.FORWARD
        : SaloonSwing.awayFrom(state.get(FACING), pusher.getPos(), pos);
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
    settle(world, pos, swing);
    settle(world, otherHalf(pos, state), swing);
    playSwingSound(world, pos, swing.isOpen());
    world.emitGameEvent(pusher, swing.isOpen() ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    if (swing.isOpen()) {
      world.scheduleBlockTick(lowerHalf(pos, state), this, RETURN_TO_REST_TICKS);
    }
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    if (state.get(SWING).isOpen() && !state.get(POWERED)) {
      swingTo(world, pos, state, SaloonSwing.RESTING, null);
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
    return leafOnly(super.getOutlineShape(state, world, pos, context), state);
  }

  private static VoxelShape leafOnly(final VoxelShape wholeDoor, final BlockState state) {
    return VoxelShapes.combine(wholeDoor, leafBandFor(state), BooleanBiFunction.AND);
  }

  private static VoxelShape leafBandFor(final BlockState state) {
    return state.get(HALF) == DoubleBlockHalf.LOWER ? LOWER_LEAF : UPPER_LEAF;
  }

  private void playSwingSound(final World world, final BlockPos pos, final boolean open) {
    final BlockSetType sounds = getBlockSetType();
    world.playSound(
        null,
        pos,
        open ? sounds.doorOpen() : sounds.doorClose(),
        SoundCategory.BLOCKS,
        1.0f,
        world.getRandom().nextFloat() * 0.1f + 0.9f);
  }

  private void settle(final World world, final BlockPos pos, final SaloonSwing swing) {
    final BlockState standing = world.getBlockState(pos);
    if (standing.isOf(this)) {
      world.setBlockState(
          pos, standing.with(SWING, swing).with(OPEN, swing.isOpen()), Block.NOTIFY_LISTENERS);
    }
  }

  private void settlePower(final World world, final BlockPos pos, final boolean powered) {
    final BlockState standing = world.getBlockState(pos);
    if (standing.isOf(this)) {
      world.setBlockState(pos, standing.with(POWERED, powered), Block.NOTIFY_LISTENERS);
    }
  }

  private static BlockPos otherHalf(final BlockPos pos, final BlockState state) {
    return state.get(HALF) == DoubleBlockHalf.LOWER ? pos.up() : pos.down();
  }

  private static BlockPos lowerHalf(final BlockPos pos, final BlockState state) {
    return state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
  }
}
