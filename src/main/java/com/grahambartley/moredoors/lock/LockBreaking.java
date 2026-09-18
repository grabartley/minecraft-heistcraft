package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.attachment.DoorRemovalCause;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class LockBreaking {

  private LockBreaking() {}

  public static void register() {
    PlayerBlockBreakEvents.BEFORE.register(
        (world, player, pos, state, blockEntity) -> {
          if (world instanceof ServerWorld serverWorld) {
            recover(serverWorld, pos, player);
          }
          return true;
        });
  }

  static void recover(final ServerWorld world, final BlockPos pos, final PlayerEntity player) {
    LockAnchor.of(world, pos)
        .flatMap(anchor -> DoorLocks.take(world, anchor).map(lock -> new Recovered(anchor, lock)))
        .filter(
            recovered ->
                LockRemoval.dropsItem(
                    DoorRemovalCause.BROKEN,
                    player != null && player.isCreative(),
                    ServerConfigHolder.current().locks().dropLockOnBreak(),
                    recovered.lock().locked()))
        .ifPresent(
            recovered -> Block.dropStack(world, recovered.anchor(), recovered.lock().asItem()));
  }

  private record Recovered(BlockPos anchor, DoorLock lock) {}
}
