package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.vault.alarm.VaultAlarm;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.clock.HeldPlaces;
import com.grahambartley.heistcraft.vault.enemy.ShiftChanges;
import com.grahambartley.heistcraft.vault.failsafe.FailsafeClock;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.heat.HeatCooling;
import com.grahambartley.heistcraft.vault.heat.HeatRules;
import com.grahambartley.heistcraft.vault.loot.PrizeRolling;
import com.grahambartley.heistcraft.vault.result.HeistRecorder;
import com.grahambartley.heistcraft.vault.seal.SealedDoorKeeper;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;

final class VaultTicker {

  static final int TICKS_PER_SECOND = 20;

  private VaultTicker() {}

  static void register() {
    ServerTickEvents.END_WORLD_TICK.register(VaultTicker::tick);
  }

  private static void tick(final ServerWorld world) {
    ShiftChanges.tick(world);
    if (world.getTime() % TICKS_PER_SECOND == 0) {
      VaultSites.of(world).active().forEach(site -> second(world, site));
    }
  }

  private static void second(final ServerWorld world, final VaultSite site) {
    final VaultSites sites = VaultSites.of(world);
    final long now = world.getTime();
    HeistClocks.second(world, site);
    HeldPlaces.second(world, site);
    PrizeRolling.second(world, site);
    final boolean present = VaultOccupants.track(world, site);
    HeistRecorder.second(world, sites.latest(site));
    final VaultSite tracked = sites.latest(site);
    final boolean anyoneInside =
        HeatRules.countsAsInside(
            present, tracked.run().heldUntil(), now, VaultRestoration.isRearmDue(world, tracked));
    if (anyoneInside) {
      sites.updateRun(site.key(), run -> run.withLastInside(now));
    }
    HeatCooling.second(world, sites.latest(site), present, anyoneInside);
    FailsafeClock.second(world, sites.latest(site));
    final VaultSite settled = sites.latest(site);
    VaultAlarm.pulse(world, settled, now);
    SealedDoorKeeper.closeStragglers(world, settled);
    ShiftChanges.second(world, settled);
    if (!anyoneInside) {
      VaultRestoration.rearmWhenDue(world, settled);
    }
  }
}
