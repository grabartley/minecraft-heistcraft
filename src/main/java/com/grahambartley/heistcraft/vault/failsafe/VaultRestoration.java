package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultLamps;
import com.grahambartley.heistcraft.vault.alarm.VaultShutters;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.GameDays;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public final class VaultRestoration {

  public static final long RETRY_TICKS = 600L;

  private VaultRestoration() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(VaultRestoration::step);
  }

  public static void afterFailsafe(final ServerWorld world, final VaultSite site) {
    VaultRestores.of(world).start(RestoreJob.over(site.key(), site.bounds(), true, false));
  }

  public static void rearm(final ServerWorld world, final VaultSite site) {
    VaultRestores.of(world)
        .start(
            RestoreJob.over(site.key(), site.bounds(), false, true)
                .arming(
                    InteriorRebuild.rerolls(site)
                        ? site.sockets().stream().map(VaultSocket::box).toList()
                        : List.of()));
  }

  public static void rearmWhenDue(final ServerWorld world, final VaultSite site) {
    if (isRearmDue(world, site) && !VaultRestores.of(world).isRunning(site.key())) {
      rearm(world, site);
    }
    if (site.run().crewsForgotten(world.getTime(), rearmDays() * GameDays.TICKS_PER_DAY)) {
      VaultSites.of(world).updateRun(site.key(), VaultRun::withoutCrews);
    }
  }

  public static boolean isRearmDue(final ServerWorld world, final VaultSite site) {
    return site.run().rearmDue(GameDays.today(world), rearmDays());
  }

  private static int rearmDays() {
    return ServerConfigHolder.current().vaults().rearmDays();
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
      } else if ((!site.get().active() || !site.get().run().band().atLeast(HeatBand.ALARM))
          && walk(world, restores, site.get(), job)) {
        return;
      }
    }
  }

  private static boolean walk(
      final ServerWorld world,
      final VaultRestores restores,
      final VaultSite site,
      final RestoreJob job) {
    if (job.armsNext()) {
      return arm(world, restores, site, job);
    }
    final ChunkPos chunk = job.next();
    if (!SiteChunks.editable(world, chunk)) {
      SiteChunks.request(world, chunk);
      return true;
    }
    restore(world, site, job, chunk);
    finish(world, restores, job.advanced());
    return true;
  }

  private static boolean arm(
      final ServerWorld world,
      final VaultRestores restores,
      final VaultSite site,
      final RestoreJob job) {
    if (!site.active()) {
      finish(world, restores, job.armed());
      return true;
    }
    if (world.getTime() < job.retryAt()) {
      return false;
    }
    if (InteriorRebuild.playerNearby(world, site)) {
      restores.save(job.retriedAt(world.getTime() + RETRY_TICKS));
      return false;
    }
    final List<ChunkPos> chunks = job.rebuildChunks();
    final List<ChunkPos> unloaded =
        Stream.concat(chunks.stream(), FixtureReset.chunks(site))
            .distinct()
            .filter(chunk -> !SiteChunks.editable(world, chunk))
            .toList();
    if (!unloaded.isEmpty()) {
      unloaded.forEach(chunk -> SiteChunks.request(world, chunk));
      return true;
    }
    final VaultSite armed = VaultSites.of(world).update(site.key(), VaultSite::rearmed);
    final Optional<VaultSite> rolled =
        chunks.isEmpty() || !InteriorRebuild.rerolls(armed)
            ? Optional.empty()
            : rerolled(world, armed);
    rolled.ifPresent(
        layout -> chunks.forEach(chunk -> InteriorRebuild.rebuildIn(world, layout, chunk)));
    FixtureReset.reset(world, VaultSites.of(world).latest(armed));
    finish(world, restores, job.armed());
    VaultEvents.ARMED.invoker().onSiteChanged(world, VaultSites.of(world).latest(armed));
    return true;
  }

  private static Optional<VaultSite> rerolled(final ServerWorld world, final VaultSite site) {
    try {
      return Optional.of(InteriorRebuild.reroll(world, site));
    } catch (final IllegalStateException failed) {
      HeistCraft.LOGGER.warn(
          "Vault at {} keeps its rooms because its room pools no longer roll: {}",
          site.entrance(),
          failed.getMessage());
      return Optional.empty();
    }
  }

  private static void finish(
      final ServerWorld world, final VaultRestores restores, final RestoreJob job) {
    restores.save(job);
    if (job.isDone() && job.afterFailsafe()) {
      FailsafeCells.of(world).forgetFluids(job.site());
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
