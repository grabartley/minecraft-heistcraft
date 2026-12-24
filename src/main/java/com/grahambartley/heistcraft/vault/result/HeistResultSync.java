package com.grahambartley.heistcraft.vault.result;

import com.grahambartley.heistcraft.network.HeistResultPayload;
import com.grahambartley.heistcraft.vault.VaultEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class HeistResultSync {

  private HeistResultSync() {}

  public static void register() {
    VaultEvents.GOT_AWAY.register(
        (world, site, player, result) -> {
          if (ServerPlayNetworking.canSend(player, HeistResultPayload.ID)) {
            ServerPlayNetworking.send(player, new HeistResultPayload(result));
          }
        });
  }
}
