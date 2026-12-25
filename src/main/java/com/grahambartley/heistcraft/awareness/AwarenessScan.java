package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.awareness.NoticeRules.Facts;
import com.grahambartley.heistcraft.awareness.NoticeRules.Tells;
import com.grahambartley.heistcraft.config.HeistConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.pick.PickAttempts;
import com.grahambartley.heistcraft.lock.pick.PuzzleAttempts;
import com.grahambartley.heistcraft.passive.ConPassives;
import com.grahambartley.heistcraft.vault.disguise.ConcealedGuns;
import com.grahambartley.heistcraft.vault.disguise.DisguiseTags;
import com.grahambartley.heistcraft.vault.disguise.Disguises;
import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.world.VaultRooms;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.awareness.api.AwarenessEvents;
import com.grahambartley.shared.awareness.api.NoticeRate;
import com.grahambartley.shared.awareness.api.Sighting;
import com.grahambartley.shared.awareness.api.Watcher;
import com.grahambartley.shared.awareness.api.WatcherLook;
import com.grahambartley.shared.awareness.api.WatcherSight;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class AwarenessScan {

  private static final AwarenessChannel CHANNEL = HeistWatchers.CHANNEL;
  private static final Map<Onlookers, Set<UUID>> NOTICED = new EnumMap<>(Onlookers.class);

  private AwarenessScan() {}

  static void register() {
    for (final Onlookers who : Onlookers.values()) {
      NOTICED.put(who, new HashSet<>());
    }
    ServerTickEvents.END_WORLD_TICK.register(AwarenessScan::tick);
    AwarenessEvents.NOTICED.register(
        (channel, watcher, player) -> {
          if (channel == CHANNEL) {
            NOTICED.values().forEach(noticed -> noticed.add(player.getUuid()));
          }
        });
    AwarenessEvents.ALERTED.register(
        (channel, watcher, player) -> {
          if (channel == CHANNEL) {
            CrimeLog.shared().newAlert(watcher, player.getUuid());
          }
        });
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> {
          NOTICED.values().forEach(noticed -> noticed.remove(handler.player.getUuid()));
          CrimeLog.shared().forgetPlayer(handler.player.getUuid());
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          NOTICED.values().forEach(Set::clear);
          CrimeLog.shared().clear();
        });
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % AwarenessChannel.SCAN_INTERVAL_TICKS != 0) {
      return;
    }
    world.getProfiler().push("heistcraft_awareness");
    final long now = world.getServer().getTicks();
    final CrimeLog log = CrimeLog.shared();
    log.prune(now);
    final Set<UUID> robbers = log.players(Onlookers.ORDER, now);
    final Set<UUID> thieves = log.players(Onlookers.VILLAGE, now);
    for (final ServerPlayerEntity player : world.getPlayers()) {
      final UUID id = player.getUuid();
      final Optional<VaultSite> site = siteOf(world, player);
      if (!WatcherSight.seeable(player)) {
        continue;
      }
      site.ifPresent(found -> noteOngoing(world, found, player));
      if (site.isPresent() || robbers.contains(id) || isNoticed(id, Onlookers.ORDER)) {
        scan(world, site, player, Onlookers.ORDER);
      }
      if (thieves.contains(id) || isNoticed(id, Onlookers.VILLAGE)) {
        scan(world, Optional.empty(), player, Onlookers.VILLAGE);
      }
    }
    world.getProfiler().pop();
  }

  private static boolean isNoticed(final UUID player, final Onlookers who) {
    return NOTICED.get(who).contains(player);
  }

  private static void scan(
      final ServerWorld world,
      final Optional<VaultSite> site,
      final ServerPlayerEntity player,
      final Onlookers who) {
    if (!watch(world, site, player, who)) {
      NOTICED.get(who).remove(player.getUuid());
    }
  }

  private static void noteOngoing(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final UUID id = player.getUuid();
    if (PuzzleAttempts.shared().of(id).isPresent() || PickAttempts.shared().of(id).isPresent()) {
      HeistWatchers.committed(player, site, Crime.PICKING);
    }
    if (site.staffOnly(player.getBlockPos()) && !Disguises.covered(world, site, player)) {
      HeistWatchers.committed(player, site, Crime.TRESPASS);
    }
  }

  private static Optional<VaultSite> siteOf(
      final ServerWorld world, final ServerPlayerEntity player) {
    return VaultSites.of(world)
        .activeAt(player.getBlockPos())
        .map(found -> VaultRooms.of(world, found));
  }

  public static boolean watch(
      final ServerWorld world, final ServerPlayerEntity player, final Onlookers who) {
    return watch(
        world, who == Onlookers.ORDER ? siteOf(world, player) : Optional.empty(), player, who);
  }

  private static boolean watch(
      final ServerWorld world,
      final Optional<VaultSite> site,
      final ServerPlayerEntity player,
      final Onlookers who) {
    final long now = world.getServer().getTicks();
    final Seen seen = Seen.of(world, site, player, who, now);
    boolean aware = false;
    for (final LivingEntity watcher : HeistWatchers.near(world, player, who)) {
      final Watcher key = Watcher.of(watcher);
      HeistWatchers.sighting(watcher, player, seen.visibleWithin())
          .ifPresent(sighting -> judge(world, watcher, key, player, sighting, seen, now));
      if (CHANNEL.value(key, player) > 0.0) {
        aware = true;
        if (!(watcher instanceof CountingOrderEntity) && watcher instanceof MobEntity mob) {
          WatcherLook.faceWhileSearching(CHANNEL, mob, player);
        }
      }
    }
    return aware;
  }

  private static void judge(
      final ServerWorld world,
      final LivingEntity watcher,
      final Watcher key,
      final ServerPlayerEntity player,
      final Sighting sighting,
      final Seen seen,
      final long now) {
    final Facts facts = seen.factsFor(watcher, player);
    if (NoticeRules.instant(facts)) {
      CHANNEL.set(key, player, AwarenessChannel.MAX);
    } else {
      final double rate =
          NoticeRules.perSecond(
              facts,
              NoticeRate.perSecond(
                  sighting,
                  HeistWatchers.rangeOf(watcher, player, seen.visibleWithin()),
                  seen.light()),
              seen.config().noticeSpeed(),
              seen.config().suspicionGain());
      if (rate > 0.0) {
        CHANNEL.add(key, player, NoticeRate.over(rate, AwarenessChannel.SCAN_INTERVAL_TICKS));
      }
    }
    if (CHANNEL.value(key, player) <= 0.0) {
      return;
    }
    CHANNEL.saw(key, player, sighting.at());
    if (CHANNEL.value(key, player) >= AwarenessChannel.MAX) {
      CrimeLog.shared()
          .witness(key, seen.who(), player.getUuid(), now)
          .forEach(witnessed -> CrimeReports.seen(world, watcher, player, witnessed));
    }
  }

  private static boolean drawsSuspicion(final ServerPlayerEntity player, final ItemStack stack) {
    return stack.isIn(DisguiseTags.DRAWS_SUSPICION) && !ConcealedGuns.hides(player, stack);
  }

  private record Seen(
      Optional<VaultSite> site,
      Onlookers who,
      boolean crime,
      boolean intact,
      boolean recognised,
      Tells tellsAfar,
      int light,
      double visibleWithin,
      HeistConfig config) {

    static Seen of(
        final ServerWorld world,
        final Optional<VaultSite> site,
        final ServerPlayerEntity player,
        final Onlookers who,
        final long now) {
      final boolean intact =
          site.filter(found -> Disguises.covered(world, found, player)).isPresent();
      return new Seen(
          site,
          who,
          CrimeLog.shared().drawsNotice(player.getUuid(), who, now),
          intact,
          KnownFaces.recognised(player),
          intact ? tellsOf(player, site.get()) : Tells.NONE,
          NoticeRate.lightAt(world, player.getEyePos()),
          GuardSight.visibleWithin(player),
          ServerConfigHolder.current().heists());
    }

    private static Tells tellsOf(final ServerPlayerEntity player, final VaultSite site) {
      return new Tells(
          false,
          player.isSprinting()
              ? ConPassives.sprintingTell(player, NoticeRules.SPRINTING_PER_SECOND)
              : 0.0,
          drawsSuspicion(player, player.getMainHandStack())
              || drawsSuspicion(player, player.getOffHandStack()),
          player.getInventory().containsAny(stack -> stack.isIn(DisguiseTags.LOOT_BAGS)),
          site.staffOnly(player.getBlockPos())
              ? ConPassives.staffOnlyTell(player, NoticeRules.STAFF_ONLY_PER_SECOND)
              : 0.0,
          ConPassives.tellCuts(player));
    }

    private static boolean fooledByUniform(
        final CountingOrderEntity guard, final ServerPlayerEntity player) {
      return guard
          .site()
          .filter(posted -> Disguises.covered(player.getServerWorld(), posted, player))
          .isPresent();
    }

    Facts factsFor(final LivingEntity watcher, final ServerPlayerEntity player) {
      final boolean member = watcher instanceof CountingOrderEntity;
      return new Facts(
          crime,
          site.filter(found -> found.contains(watcher.getBlockPos())).isPresent(),
          site.map(found -> found.run().band()).orElse(HeatBand.QUIET),
          intact,
          member,
          watcher instanceof BailiffEntity bailiff && bailiff.challenges(player),
          watcher instanceof CountingOrderEntity guard
              && recognised
              && !fooledByUniform(guard, player),
          member && intact ? tellsAfar.from(watcher.distanceTo(player)) : Tells.NONE);
    }
  }
}
