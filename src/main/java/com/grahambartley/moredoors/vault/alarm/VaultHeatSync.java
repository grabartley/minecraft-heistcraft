package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.network.VaultHeatPayload;
import com.grahambartley.moredoors.vault.VaultEvents;
import com.grahambartley.moredoors.vault.heat.CleanRun;
import com.grahambartley.moredoors.vault.heat.HeatSource;
import com.grahambartley.moredoors.vault.seal.VaultWards;
import com.grahambartley.moredoors.vault.site.VaultRun;
import com.grahambartley.moredoors.vault.site.VaultSite;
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
    VaultEvents.LEFT.register((world, site, player) -> send(player, VaultHeatPayload.OUTSIDE));
    VaultEvents.RETIRED.register(
        (world, site) ->
            VaultAudience.of(world, site)
                .forEach(player -> send(player, VaultHeatPayload.OUTSIDE)));
  }

  private static void onHeatChanged(
      final ServerWorld world,
      final VaultSite site,
      final Optional<HeatSource> source,
      final int rise) {
    VaultAudience.of(world, site).stream()
        .filter(player -> !VaultWards.isExempt(player))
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
        CleanRun.of(run.band(), run.cleanRuns().contains(player.getUuid())),
        source,
        rise);
  }

  private static void send(final ServerPlayerEntity player, final VaultHeatPayload payload) {
    if (ServerPlayNetworking.canSend(player, VaultHeatPayload.ID)) {
      ServerPlayNetworking.send(player, payload);
    }
  }
}
