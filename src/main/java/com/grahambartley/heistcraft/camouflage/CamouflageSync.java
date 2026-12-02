package com.grahambartley.heistcraft.camouflage;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class CamouflageSync {

  private CamouflageSync() {}

  public static void register() {
    ServerPlayConnectionEvents.JOIN.register(
        (handler, sender, server) -> CamouflageBroadcaster.shared().sendSnapshot(handler.player));
    ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
        (player, origin, destination) -> CamouflageBroadcaster.shared().sendSnapshot(player));
    ServerPlayerEvents.AFTER_RESPAWN.register(
        (oldPlayer, newPlayer, alive) -> CamouflageBroadcaster.shared().sendSnapshot(newPlayer));
  }
}
