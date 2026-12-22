package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.server.world.ServerWorld;

public final class FailsafeClock {

  private static final int TICKS_PER_SECOND = 20;

  private FailsafeClock() {}

  public static void register() {
    VaultEvents.BAND_CHANGED.register(FailsafeClock::onBandChanged);
  }

  public static void second(final ServerWorld world, final VaultSite site) {
    if (!site.run().failsafeRunning()) {
      return;
    }
    final long now = world.getTime();
    final boolean watched = !VaultAudience.of(world, site).isEmpty();
    if (watched) {
      SiteChunks.hold(world, site);
    }
    if (!watched || !SiteChunks.allLoaded(world, site)) {
      VaultSites.of(world)
          .updateRun(site.key(), run -> run.withFailsafeDelayedBy(TICKS_PER_SECOND));
    } else if (now >= site.run().failsafeAtTick()) {
      final long elapsed = now - site.run().failsafeAtTick();
      if (elapsed < TICKS_PER_SECOND) {
        VaultEvents.FAILSAFE_STARTED.invoker().onSiteChanged(world, site);
      }
      VaultFailsafes.at(world, site).run(world, site, elapsed);
    }
  }

  private static void onBandChanged(
      final ServerWorld world, final VaultSite site, final HeatBand from, final HeatBand to) {
    final VaultConfig config = ServerConfigHolder.current().vaults();
    final VaultSites sites = VaultSites.of(world);
    if (to == HeatBand.FAILSAFE && config.failsafesEnabled()) {
      final long at = world.getTime() + config.failsafeWarningSeconds() * (long) TICKS_PER_SECOND;
      sites.updateRun(site.key(), run -> run.withFailsafe(at, 0, 0L));
    }
    if (to.atLeast(HeatBand.ALARM) && !from.atLeast(HeatBand.ALARM) && config.failsafesEnabled()) {
      VaultFailsafes.at(world, site).onAlarm(world, site);
    }
    if (to == HeatBand.QUIET) {
      final VaultSite cleared =
          sites.update(
              site.key(),
              current ->
                  current
                      .withRun(current.run().withFailsafe(VaultRun.NO_FAILSAFE, 0, 0L))
                      .withShift(current.shift().nextAlarm()));
      VaultFailsafes.at(world, site).onQuiet(world, cleared);
      VaultRestoration.afterFailsafe(world, cleared);
    }
  }
}
