package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.LampOuts;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultAlarm {

  private static final int TICKS_PER_SECOND = 20;
  private static final int BELL_EVERY_SECONDS = 6;
  private static final int KLAXON_EVERY_SECONDS = 2;

  private VaultAlarm() {}

  public static void register() {
    VaultEvents.BAND_CHANGED.register(VaultAlarm::onBandChanged);
    VaultEvents.ENTERED.register(VaultAlarm::onEntered);
    VaultEvents.ARMED.register(VaultBells::matchPulls);
    VaultEvents.LEFT.register((world, site, player) -> VaultBandSync.left(player));
    VaultEvents.RETIRED.register(
        (world, site) -> VaultOccupants.of(world, site).forEach(VaultBandSync::left));
    VaultHeatSync.register();
    VaultLamps.register();
    LampOuts.register();
  }

  private static void onBandChanged(
      final ServerWorld world, final VaultSite site, final HeatBand from, final HeatBand to) {
    VaultLamps.show(world, site, to);
    VaultCues.playBand(world, site, to);
    VaultBandSync.send(world, site, to);
    if (to.atLeast(HeatBand.ALARM) && !from.atLeast(HeatBand.ALARM)) {
      VaultBells.ringAll(world, site);
      VaultShutters.lower(world, site);
    }
  }

  private static void onEntered(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    VaultBells.matchPulls(world, site);
    if (site.run().band() != HeatBand.QUIET) {
      VaultCues.playBand(player, site.run().band());
      VaultBandSync.send(player, site.run().band());
    }
  }

  public static void pulse(final ServerWorld world, final VaultSite site, final long now) {
    final VaultRun run = site.run();
    final long second = now / TICKS_PER_SECOND;
    if (run.band().atLeast(HeatBand.ALARM) && second % BELL_EVERY_SECONDS == 0) {
      VaultBells.ringAll(world, site);
    }
    if (run.band().atLeast(HeatBand.ALARM) && second % KLAXON_EVERY_SECONDS == 0) {
      VaultCues.klaxon(world, site);
      VaultLamps.beat(world, site, second % (KLAXON_EVERY_SECONDS * 2) == 0);
    }
  }
}
