package com.grahambartley.heistcraft.protection;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BreakRights {

  private BreakRights() {}

  public static boolean has(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos pos) {
    return world.canPlayerModifyAt(player, pos)
        && !player.isBlockBreakingRestricted(world, pos, player.interactionManager.getGameMode());
  }

  public static boolean startBreaking(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos pos) {
    final BlockState state = world.getBlockState(pos);
    final BlockEntity blockEntity = world.getBlockEntity(pos);
    if (PlayerBlockBreakEvents.BEFORE
        .invoker()
        .beforeBlockBreak(world, player, pos, state, blockEntity)) {
      return true;
    }
    tellNotBroken(world, player, pos, state, blockEntity);
    return false;
  }

  public static boolean couldBreak(
      final ServerWorld world, final ServerPlayerEntity player, final BlockPos pos) {
    if (!has(world, player, pos) || !startBreaking(world, player, pos)) {
      return false;
    }
    tellNotBroken(world, player, pos, world.getBlockState(pos), world.getBlockEntity(pos));
    return true;
  }

  private static void tellNotBroken(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final BlockPos pos,
      final BlockState state,
      final BlockEntity blockEntity) {
    PlayerBlockBreakEvents.CANCELED
        .invoker()
        .onBlockBreakCanceled(world, player, pos, state, blockEntity);
  }
}
