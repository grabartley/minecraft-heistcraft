package com.grahambartley.heistcraft.lock;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class DoorLockSync {

  private DoorLockSync() {}

  public static void register() {
    ServerPlayConnectionEvents.JOIN.register(
        (handler, sender, server) -> DoorLockBroadcaster.shared().sendSnapshot(handler.player));
    ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
        (player, origin, destination) -> DoorLockBroadcaster.shared().sendSnapshot(player));
    ServerPlayerEvents.AFTER_RESPAWN.register(
        (oldPlayer, newPlayer, alive) -> DoorLockBroadcaster.shared().sendSnapshot(newPlayer));
  }
}
