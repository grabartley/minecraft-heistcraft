package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.network.VaultHeatPayload;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.QuietRun;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Optional;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultHeatSync {

  private VaultHeatSync() {}

  public static void register() {
    VaultEvents.HEAT_CHANGED.register(VaultHeatSync::onHeatChanged);
    VaultEvents.ENTERED.register(
        (world, site, player) -> send(player, reading(site, player, Optional.empty(), 0)));
    VaultEvents.BOX_TAKEN.register(
        (world, site, player, box, topPrize) ->
            send(player, reading(site, player, Optional.empty(), 0)));
    VaultEvents.LEFT.register((world, site, player) -> send(player, VaultHeatPayload.OUTSIDE));
    VaultEvents.RETIRED.register(
        (world, site) ->
            VaultOccupants.of(world, site)
                .forEach(player -> send(player, VaultHeatPayload.OUTSIDE)));
  }

  private static void onHeatChanged(
      final ServerWorld world,
      final VaultSite site,
      final Optional<HeatSource> source,
      final int rise) {
    VaultOccupants.of(world, site)
        .forEach(player -> send(player, reading(site, player, source, rise)));
  }

  private static VaultHeatPayload reading(
      final VaultSite site,
      final ServerPlayerEntity player,
      final Optional<HeatSource> source,
      final int rise) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final VaultRun run = site.run();
    return new VaultHeatPayload(
        true,
        run.heat(),
        run.band(),
        config.heatStirring(),
        config.heatAlarm(),
        config.heatFailsafe(),
        QuietRun.of(run, player.getUuid()),
        source,
        rise);
  }

  private static void send(final ServerPlayerEntity player, final VaultHeatPayload payload) {
    if (ServerPlayNetworking.canSend(player, VaultHeatPayload.ID)) {
      ServerPlayNetworking.send(player, payload);
    }
  }
}
