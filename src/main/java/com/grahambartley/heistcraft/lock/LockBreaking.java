package com.grahambartley.heistcraft.lock;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.server.world.ServerWorld;

public final class LockBreaking {

  private LockBreaking() {}

  public static void register() {
    PlayerBlockBreakEvents.BEFORE.register(
        (world, player, pos, state, blockEntity) -> {
          if (world instanceof ServerWorld serverWorld) {
            LockBreakers.starts(serverWorld, player, pos);
          }
          return true;
        });
    PlayerBlockBreakEvents.AFTER.register(
        (world, player, pos, state, blockEntity) -> LockBreakers.finishes());
    PlayerBlockBreakEvents.CANCELED.register(
        (world, player, pos, state, blockEntity) -> LockBreakers.finishes());
    ServerTickEvents.END_SERVER_TICK.register(server -> LockBreakers.forgetAll());
  }
}
