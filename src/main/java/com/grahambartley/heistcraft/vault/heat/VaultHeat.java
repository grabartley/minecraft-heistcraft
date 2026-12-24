package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultHeat {

  private VaultHeat() {}

  public static void add(final ServerWorld world, final BlockPos pos, final HeatSource source) {
    addAmount(world, pos, source, source.heat());
  }

  public static void addAmount(
      final ServerWorld world, final BlockPos pos, final HeatSource source, final int amount) {
    heardAt(world, pos, site -> raise(world, site, source, amount));
  }

  public static void add(final ServerWorld world, final VaultSite site, final HeatSource source) {
    raise(world, site, source, source.heat());
  }

  public static void raise(
      final ServerWorld world, final VaultSite site, final HeatSource source, final int amount) {
    final VaultRun run = VaultSites.of(world).latest(site).run();
    if (!HeatRules.counts(source, run.band())) {
      return;
    }
    final VaultConfig config = ServerConfigHolder.current().vaults();
    setHeat(
        world,
        site,
        HeatRules.raised(
            run.heat(),
            HeatRules.gained(amount, config.heatGain()),
            HeatRules.highestFrom(source, config.heatFailsafe())),
        Optional.of(source));
  }

  public static void raiseToBand(
      final ServerWorld world, final VaultSite site, final HeatBand band, final HeatSource source) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    setHeat(
        world,
        site,
        Math.max(VaultSites.of(world).latest(site).run().heat(), HeatBand.floorOf(band, config)),
        Optional.of(source));
  }

  public static void raiseToBandAt(
      final ServerWorld world, final BlockPos pos, final HeatBand band, final HeatSource source) {
    heardAt(world, pos, site -> raiseToBand(world, site, band, source));
  }

  private static void heardAt(
      final ServerWorld world, final BlockPos pos, final Consumer<VaultSite> raise) {
    siteAt(world, pos)
        .ifPresent(
            site -> {
              VaultEvents.NOISE
                  .invoker()
                  .onNoise(world, site, HeardNoise.noise(pos, world.getTime()));
              raise.accept(site);
            });
  }

  public static void setHeat(final ServerWorld world, final VaultSite site, final int heat) {
    setHeat(world, site, heat, Optional.empty());
  }

  private static void setHeat(
      final ServerWorld world,
      final VaultSite site,
      final int heat,
      final Optional<HeatSource> source) {
    if (!site.active()) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final VaultSite latest = sites.latest(site);
    final HeatBand from = latest.run().band();
    final int rise = heat - latest.run().heat();
    final HeatBand to = HeatBand.of(heat, config);
    final VaultSite updated = sites.updateRun(latest.key(), run -> run.withHeat(heat, to));
    if (from != to) {
      VaultEvents.BAND_CHANGED.invoker().onBandChanged(world, updated, from, to);
    }
    if (rise != 0) {
      VaultEvents.HEAT_CHANGED.invoker().onHeatChanged(world, updated, source, rise);
    }
  }

  private static Optional<VaultSite> siteAt(final ServerWorld world, final BlockPos pos) {
    return VaultSites.of(world).activeAt(pos);
  }
}
