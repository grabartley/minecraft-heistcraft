package com.grahambartley.heistcraft.vault.result;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.disguise.Disguises;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class HeistRecorder {

  private HeistRecorder() {}

  public static void register() {
    VaultEvents.EMERALDS_TAKEN.register(
        (world, site, player, emeralds) ->
            record(world, site, player, deeds -> deeds.withEmeralds(emeralds)));
    VaultEvents.BAND_CHANGED.register((world, site, from, to) -> heardAlarm(world, site));
    VaultEvents.LEFT.register(
        (world, site, player) ->
            VaultSites.of(world)
                .updateRun(site.key(), run -> run.withoutScouting(player.getUuid())));
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> {
          if (entity instanceof ServerPlayerEntity player) {
            recordHere(player, HeistDeeds::withDeath);
          }
        });
  }

  public static void second(final ServerWorld world, final VaultSite site) {
    heardAlarm(world, site);
    for (final ServerPlayerEntity player : VaultOccupants.of(world, site)) {
      if (Disguises.covered(world, site, player)) {
        record(world, site, player, HeistDeeds::asDisguised);
      }
    }
  }

  private static void heardAlarm(final ServerWorld world, final VaultSite site) {
    if (site.run().band().atLeast(HeatBand.ALARM)) {
      VaultOccupants.of(world, site)
          .forEach(player -> record(world, site, player, HeistDeeds::asLoud));
    }
  }

  public static void firedLoud(final ServerPlayerEntity player) {
    recordHere(player, HeistDeeds::asLoud);
  }

  public static void wentDown(final ServerPlayerEntity player) {
    recordHere(player, HeistDeeds::withDown);
  }

  private static void recordHere(
      final ServerPlayerEntity player, final UnaryOperator<HeistDeeds> change) {
    if (!VaultWards.isExempt(player)) {
      final ServerWorld world = player.getServerWorld();
      VaultSites.of(world)
          .activeAt(player.getBlockPos())
          .ifPresent(site -> record(world, site, player, change));
    }
  }

  private static void record(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final UnaryOperator<HeistDeeds> change) {
    VaultSites.of(world).updateRun(site.key(), run -> run.withDeeds(player.getUuid(), change));
  }
}
