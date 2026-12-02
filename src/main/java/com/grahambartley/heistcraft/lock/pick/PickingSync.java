package com.grahambartley.heistcraft.lock.pick;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class PickingSync {

  private static final PickingRoster ROSTER = new PickingRoster();

  private PickingSync() {}

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(
        server ->
            ROSTER
                .changedTo(Pickers.current())
                .ifPresent(pickers -> PickingBroadcaster.shared().pickersChanged(server, pickers)));
    ServerPlayConnectionEvents.JOIN.register(
        (handler, sender, server) ->
            PickingBroadcaster.shared().sendSnapshot(handler.player, Pickers.current()));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> ROSTER.forget());
  }
}
