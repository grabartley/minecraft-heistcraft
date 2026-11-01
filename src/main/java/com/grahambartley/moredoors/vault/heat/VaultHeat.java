package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.config.VaultConfig;
import com.grahambartley.moredoors.vault.VaultEvents;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultHeat {

  private VaultHeat() {}

  public static void add(final ServerWorld world, final BlockPos pos, final HeatSource source) {
    addAmount(world, pos, source.heat());
  }

  public static void addAmount(final ServerWorld world, final BlockPos pos, final int amount) {
    siteAt(world, pos)
        .ifPresent(
            site -> {
              VaultEvents.NOISE.invoker().onNoise(world, site, pos);
              raise(world, site, amount);
            });
  }

  public static void raise(final ServerWorld world, final VaultSite site, final int amount) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    setHeat(
        world,
        site,
        HeatRules.raised(site.run().heat(), HeatRules.gained(amount, config.heatGain())));
  }

  public static void raiseToBand(
      final ServerWorld world, final VaultSite site, final HeatBand band) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    setHeat(world, site, Math.max(site.run().heat(), HeatBand.floorOf(band, config)));
  }

  public static void setHeat(final ServerWorld world, final VaultSite site, final int heat) {
    if (site.run().retired()) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final VaultSite latest = sites.byKey(site.key()).orElse(site);
    final HeatBand from = latest.run().band();
    final HeatBand to = HeatBand.of(heat, config);
    final VaultSite updated = sites.updateRun(latest.key(), run -> run.withHeat(heat, to));
    if (from != to) {
      VaultEvents.BAND_CHANGED.invoker().onBandChanged(world, updated, from, to);
    }
  }

  private static Optional<VaultSite> siteAt(final ServerWorld world, final BlockPos pos) {
    return VaultSites.of(world).at(pos).filter(site -> !site.run().retired());
  }
}
