package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.network.VaultBandPayload;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultBandSync {

  private VaultBandSync() {}

  public static void send(final ServerWorld world, final VaultSite site, final HeatBand band) {
    VaultAudience.alive(world, site).forEach(player -> send(player, band));
  }

  public static void send(final ServerPlayerEntity player, final HeatBand band) {
    if (ServerPlayNetworking.canSend(player, VaultBandPayload.ID)) {
      ServerPlayNetworking.send(player, new VaultBandPayload(band));
    }
  }

  public static void left(final ServerPlayerEntity player) {
    send(player, HeatBand.QUIET);
  }
}
