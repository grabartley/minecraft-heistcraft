package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public final class LockPicking {

  private LockPicking() {}

  public static void register() {
    ServerTickEvents.END_SERVER_TICK.register(server -> PickAttempts.shared().tick(server));
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> PickAttempts.shared().clear());
  }
}
