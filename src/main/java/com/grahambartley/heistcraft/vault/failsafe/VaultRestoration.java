package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultLamps;
import com.grahambartley.heistcraft.vault.alarm.VaultShutters;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public final class VaultRestoration {

  private VaultRestoration() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(VaultRestoration::step);
    VaultEvents.ARMED.register(VaultRestoration::afterRearm);
  }

  public static void afterFailsafe(final ServerWorld world, final VaultSite site) {
    VaultRestores.of(world).start(RestoreJob.over(site.key(), site.bounds(), true, false));
  }

  public static void afterRearm(final ServerWorld world, final VaultSite site) {
    final VaultSite rolled = InteriorRebuild.reroll(world, site);
    final RestoreJob job = RestoreJob.over(rolled.key(), rolled.bounds(), false, true);
    VaultRestores.of(world)
        .start(
            rolled == site
                ? job
                : job.rebuilding(rolled.sockets().stream().map(VaultSocket::box).toList()));
  }

  private static void step(final ServerWorld world) {
    final VaultSites sites = VaultSites.of(world);
    if (sites.isEmpty()) {
      return;
    }
    final VaultRestores restores = VaultRestores.of(world);
    for (final RestoreJob job : restores.jobs()) {
      final Optional<VaultSite> site = sites.byKey(job.site());
      if (site.isEmpty()) {
        restores.drop(job.site());
      } else if (site.get().run().retired() || !site.get().run().band().atLeast(HeatBand.ALARM)) {
        walk(world, restores, site.get(), job);
        return;
      }
    }
  }

  private static void walk(
      final ServerWorld world,
      final VaultRestores restores,
      final VaultSite site,
      final RestoreJob job) {
    final ChunkPos chunk = job.next();
    if (!SiteChunks.editable(world, chunk)) {
      SiteChunks.request(world, chunk);
      return;
    }
    if (job.rebuildsNext()) {
      if (InteriorRebuild.occupied(world, site)) {
        return;
      }
      InteriorRebuild.rebuildIn(world, site, chunk);
    } else {
      restore(world, site, job, chunk);
    }
    final RestoreJob advanced = job.advanced();
    restores.save(advanced);
    if (advanced.isDone() && job.afterFailsafe()) {
      FailsafeCells.of(world).forgetFluids(site.key());
    }
  }

  private static void restore(
      final ServerWorld world, final VaultSite site, final RestoreJob job, final ChunkPos chunk) {
    if (job.afterFailsafe()) {
      VaultFailsafes.at(world, site).restoreIn(world, site, chunk);
      VaultShutters.raiseIn(world, site, chunk);
      VaultLamps.showIn(world, site, chunk);
    }
    if (job.afterRearm()) {
      FloorDrop.restoreIn(world, site, chunk);
    }
  }
}
