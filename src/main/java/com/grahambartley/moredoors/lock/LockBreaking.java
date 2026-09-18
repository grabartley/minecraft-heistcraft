package com.grahambartley.moredoors.lock;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

public final class LockBreaking {

  private LockBreaking() {}

  public static void register() {
    PlayerBlockBreakEvents.BEFORE.register(
        (world, player, pos, state, blockEntity) -> {
          LockBreakers.starts(player);
          return true;
        });
    PlayerBlockBreakEvents.AFTER.register(
        (world, player, pos, state, blockEntity) -> LockBreakers.finishes());
    PlayerBlockBreakEvents.CANCELED.register(
        (world, player, pos, state, blockEntity) -> LockBreakers.finishes());
  }
}
