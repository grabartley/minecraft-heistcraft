package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;

public final class KeyholeSignal {

  public static final float CLICK_VOLUME = 0.3f;
  public static final float CLICK_PITCH = 0.8f;

  private KeyholeSignal() {}

  public static void pulse(final ServerWorld world, final BlockPos pos) {
    if (world.getBlockEntity(pos) instanceof KeyholeSwitchBlockEntity entity) {
      final int ticks = ServerConfigHolder.current().switches().keyholePulseTicks();
      entity.pulseUntil(world.getTime() + ticks);
      show(world, pos, true);
      world.scheduleBlockTick(pos, world.getBlockState(pos).getBlock(), ticks);
    }
  }

  public static void latch(final ServerWorld world, final BlockPos pos) {
    if (world.getBlockEntity(pos) instanceof KeyholeSwitchBlockEntity entity
        && entity.flipLatch(world.getTime())) {
      show(world, pos, entity.isLatched() || entity.pulseEnds() > world.getTime());
    }
  }

  static void tick(final ServerWorld world, final BlockPos pos) {
    if (!(world.getBlockEntity(pos) instanceof KeyholeSwitchBlockEntity entity)
        || entity.isLatched()) {
      return;
    }
    final long left = entity.pulseEnds() - world.getTime();
    if (left > 0) {
      world.scheduleBlockTick(pos, world.getBlockState(pos).getBlock(), (int) left);
      return;
    }
    show(world, pos, false);
    SoundPlayer.shared()
        .atBlock(
            world,
            pos,
            SoundCue.block(SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF, CLICK_VOLUME, CLICK_PITCH));
  }

  private static void show(final ServerWorld world, final BlockPos pos, final boolean powered) {
    final BlockState state = world.getBlockState(pos);
    if (state.getBlock() instanceof KeyholeSwitchBlock block
        && state.get(KeyholeSwitchBlock.POWERED) != powered) {
      final BlockState updated = state.with(KeyholeSwitchBlock.POWERED, powered);
      world.setBlockState(pos, updated, Block.NOTIFY_ALL);
      block.updateNeighbors(updated, world, pos);
    }
  }
}
