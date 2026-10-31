package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.vault.VaultEvents;
import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.site.VaultRun;
import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultAlarm {

  private static final int TICKS_PER_SECOND = 20;
  private static final int BELL_EVERY_SECONDS = 6;
  private static final int KLAXON_EVERY_SECONDS = 2;

  private VaultAlarm() {}

  public static void register() {
    VaultEvents.BAND_CHANGED.register(VaultAlarm::onBandChanged);
    VaultEvents.RESTORED.register(VaultAlarm::onRestored);
    VaultEvents.ENTERED.register(VaultAlarm::onEntered);
  }

  private static void onBandChanged(
      final ServerWorld world, final VaultSite site, final HeatBand from, final HeatBand to) {
    VaultLamps.show(world, site, to);
    VaultCues.playBand(world, site, to);
    if (to.atLeast(HeatBand.ALARM) && !from.atLeast(HeatBand.ALARM)) {
      VaultBells.ringAll(world, site);
      VaultShutters.lower(world, site);
    }
  }

  private static void onRestored(final ServerWorld world, final VaultSite site) {
    VaultShutters.raise(world, site);
  }

  private static void onEntered(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    if (site.run().band() != HeatBand.QUIET) {
      VaultCues.playBand(player, site.run().band());
    }
  }

  public static void pulse(final ServerWorld world, final VaultSite site, final long now) {
    final VaultRun run = site.run();
    final long second = now / TICKS_PER_SECOND;
    if (run.band().atLeast(HeatBand.ALARM) && second % BELL_EVERY_SECONDS == 0) {
      VaultBells.ringAll(world, site);
    }
    if (run.band() == HeatBand.FAILSAFE && second % KLAXON_EVERY_SECONDS == 0) {
      warn(world, site, now, second);
    }
  }

  private static void warn(
      final ServerWorld world, final VaultSite site, final long now, final long second) {
    final VaultRun run = site.run();
    final boolean warning = run.failsafeRunning() && now < run.failsafeAtTick();
    if (warning) {
      VaultCues.klaxon(world, site);
    }
    final boolean dimmed = warning && second % (KLAXON_EVERY_SECONDS * 2) == 0;
    VaultLamps.show(world, site, dimmed ? HeatBand.ALARM : HeatBand.FAILSAFE);
  }
}
