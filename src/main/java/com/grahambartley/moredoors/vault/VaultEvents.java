package com.grahambartley.moredoors.vault;

import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.site.VaultSite;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultEvents {

  public static final Event<BandChanged> BAND_CHANGED =
      EventFactory.createArrayBacked(
          BandChanged.class,
          listeners ->
              (world, site, from, to) -> {
                for (final BandChanged listener : listeners) {
                  listener.onBandChanged(world, site, from, to);
                }
              });

  public static final Event<SiteChanged> ARMED =
      EventFactory.createArrayBacked(
          SiteChanged.class,
          listeners ->
              (world, site) -> {
                for (final SiteChanged listener : listeners) {
                  listener.onSiteChanged(world, site);
                }
              });

  public static final Event<SiteChanged> RESTORED =
      EventFactory.createArrayBacked(
          SiteChanged.class,
          listeners ->
              (world, site) -> {
                for (final SiteChanged listener : listeners) {
                  listener.onSiteChanged(world, site);
                }
              });

  public static final Event<SiteChanged> RETIRED =
      EventFactory.createArrayBacked(
          SiteChanged.class,
          listeners ->
              (world, site) -> {
                for (final SiteChanged listener : listeners) {
                  listener.onSiteChanged(world, site);
                }
              });

  public static final Event<PlayerAtSite> ENTERED =
      EventFactory.createArrayBacked(
          PlayerAtSite.class,
          listeners ->
              (world, site, player) -> {
                for (final PlayerAtSite listener : listeners) {
                  listener.onPlayerAtSite(world, site, player);
                }
              });

  public static final Event<PlayerAtSite> LEFT =
      EventFactory.createArrayBacked(
          PlayerAtSite.class,
          listeners ->
              (world, site, player) -> {
                for (final PlayerAtSite listener : listeners) {
                  listener.onPlayerAtSite(world, site, player);
                }
              });

  private VaultEvents() {}

  @FunctionalInterface
  public interface BandChanged {

    void onBandChanged(ServerWorld world, VaultSite site, HeatBand from, HeatBand to);
  }

  @FunctionalInterface
  public interface SiteChanged {

    void onSiteChanged(ServerWorld world, VaultSite site);
  }

  @FunctionalInterface
  public interface PlayerAtSite {

    void onPlayerAtSite(ServerWorld world, VaultSite site, ServerPlayerEntity player);
  }
}
