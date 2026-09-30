package com.grahambartley.moredoors.knock;

import com.grahambartley.moredoors.registry.ModBlockSetTypes;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import net.minecraft.block.BlockState;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class DoorbellBlock extends ButtonBlock {

  public static final int PRESS_TICKS = 20;
  public static final float CLICK_VOLUME = 1.0f;
  public static final float CLICK_PITCH = 1.0f;

  public DoorbellBlock(final Settings settings) {
    super(ModBlockSetTypes.DOORBELL, PRESS_TICKS, settings);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return DoorbellShapes.of(state.get(FACE), state.get(FACING), state.get(POWERED));
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    final boolean alreadyPressed = state.get(POWERED);
    final ActionResult result = super.onUse(state, world, pos, player, hit);
    if (!alreadyPressed && world instanceof ServerWorld server) {
      DoorbellRinging.ring(server, pos, player);
    }
    return result;
  }

  @Override
  protected int getWeakRedstonePower(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final Direction direction) {
    if (world.getBlockState(pos.offset(direction.getOpposite())).getBlock() instanceof DoorBlock) {
      return 0;
    }
    return super.getWeakRedstonePower(state, world, pos, direction);
  }

  @Override
  protected int getStrongRedstonePower(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final Direction direction) {
    return 0;
  }

  @Override
  protected void playClickSound(
      final PlayerEntity player,
      final WorldAccess world,
      final BlockPos pos,
      final boolean powered) {
    SoundPlayer.shared()
        .atBlockFor(
            world,
            powered ? player : null,
            pos,
            SoundCue.block(getClickSound(powered), CLICK_VOLUME, CLICK_PITCH));
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    final long stillRinging = DoorbellRinging.ticksUntilReady(world, pos);
    if (state.get(POWERED) && stillRinging > 0) {
      world.scheduleBlockTick(pos, this, (int) stillRinging);
      return;
    }
    super.scheduledTick(state, world, pos, random);
  }
}
