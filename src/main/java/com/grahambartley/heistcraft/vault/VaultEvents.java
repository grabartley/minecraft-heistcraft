package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.result.HeistBonus;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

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

  public static final Event<HeatChanged> HEAT_CHANGED =
      EventFactory.createArrayBacked(
          HeatChanged.class,
          listeners ->
              (world, site, source, rise) -> {
                for (final HeatChanged listener : listeners) {
                  listener.onHeatChanged(world, site, source, rise);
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

  public static final Event<SiteChanged> RETIRED =
      EventFactory.createArrayBacked(
          SiteChanged.class,
          listeners ->
              (world, site) -> {
                for (final SiteChanged listener : listeners) {
                  listener.onSiteChanged(world, site);
                }
              });

  public static final Event<SiteChanged> FAILSAFE_RAN =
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

  public static final Event<Bonuses> BONUSES =
      EventFactory.createArrayBacked(
          Bonuses.class,
          listeners ->
              (world, site, player, result, bonuses) -> {
                for (final Bonuses listener : listeners) {
                  listener.addBonuses(world, site, player, result, bonuses);
                }
              });

  public static final Event<GotAway> GOT_AWAY =
      EventFactory.createArrayBacked(
          GotAway.class,
          listeners ->
              (world, site, player, result) -> {
                for (final GotAway listener : listeners) {
                  listener.onGotAway(world, site, player, result);
                }
              });

  public static final Event<PlayerAtSite> DOOR_DRILLED =
      EventFactory.createArrayBacked(
          PlayerAtSite.class,
          listeners ->
              (world, site, player) -> {
                for (final PlayerAtSite listener : listeners) {
                  listener.onPlayerAtSite(world, site, player);
                }
              });

  public static final Event<PlayerAtSite> DEED_USED =
      EventFactory.createArrayBacked(
          PlayerAtSite.class,
          listeners ->
              (world, site, player) -> {
                for (final PlayerAtSite listener : listeners) {
                  listener.onPlayerAtSite(world, site, player);
                }
              });

  public static final Event<PlayerAtSite> AUDITOR_DEFEATED =
      EventFactory.createArrayBacked(
          PlayerAtSite.class,
          listeners ->
              (world, site, player) -> {
                for (final PlayerAtSite listener : listeners) {
                  listener.onPlayerAtSite(world, site, player);
                }
              });

  public static final Event<BoxTaken> BOX_TAKEN =
      EventFactory.createArrayBacked(
          BoxTaken.class,
          listeners ->
              (world, site, player, box, topPrize) -> {
                for (final BoxTaken listener : listeners) {
                  listener.onBoxTaken(world, site, player, box, topPrize);
                }
              });

  public static final Event<EmeraldsTaken> EMERALDS_TAKEN =
      EventFactory.createArrayBacked(
          EmeraldsTaken.class,
          listeners ->
              (world, site, player, emeralds) -> {
                for (final EmeraldsTaken listener : listeners) {
                  listener.onEmeraldsTaken(world, site, player, emeralds);
                }
              });

  public static final Event<SiteNoise> NOISE =
      EventFactory.createArrayBacked(
          SiteNoise.class,
          listeners ->
              (world, site, heard) -> {
                for (final SiteNoise listener : listeners) {
                  listener.onNoise(world, site, heard);
                }
              });

  public static final Event<FixtureFound> FIXTURE_FOUND =
      EventFactory.createArrayBacked(
          FixtureFound.class,
          listeners ->
              (world, site, fixture, pos) -> {
                for (final FixtureFound listener : listeners) {
                  listener.onFixtureFound(world, site, fixture, pos);
                }
              });

  public static final Event<WallBlownOpen> WALL_BLOWN_OPEN =
      EventFactory.createArrayBacked(
          WallBlownOpen.class,
          listeners ->
              (world, wall, intruder) -> {
                for (final WallBlownOpen listener : listeners) {
                  listener.onWallBlownOpen(world, wall, intruder);
                }
              });

  private VaultEvents() {}

  @FunctionalInterface
  public interface BandChanged {

    void onBandChanged(ServerWorld world, VaultSite site, HeatBand from, HeatBand to);
  }

  @FunctionalInterface
  public interface HeatChanged {

    void onHeatChanged(ServerWorld world, VaultSite site, Optional<HeatSource> source, int rise);
  }

  @FunctionalInterface
  public interface BoxTaken {

    void onBoxTaken(
        ServerWorld world,
        VaultSite site,
        ServerPlayerEntity player,
        BlockPos box,
        boolean topPrize);
  }

  @FunctionalInterface
  public interface EmeraldsTaken {

    void onEmeraldsTaken(
        ServerWorld world, VaultSite site, ServerPlayerEntity player, int emeralds);
  }

  @FunctionalInterface
  public interface Bonuses {

    void addBonuses(
        ServerWorld world,
        VaultSite site,
        ServerPlayerEntity player,
        HeistResult result,
        Consumer<HeistBonus> bonuses);
  }

  @FunctionalInterface
  public interface GotAway {

    void onGotAway(
        ServerWorld world, VaultSite site, ServerPlayerEntity player, HeistResult result);
  }

  @FunctionalInterface
  public interface FixtureFound {

    void onFixtureFound(ServerWorld world, VaultSite site, VaultFixture fixture, BlockPos pos);
  }

  @FunctionalInterface
  public interface WallBlownOpen {

    void onWallBlownOpen(ServerWorld world, BlockPos wall, ServerPlayerEntity intruder);
  }

  @FunctionalInterface
  public interface SiteNoise {

    void onNoise(ServerWorld world, VaultSite site, HeardNoise heard);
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
