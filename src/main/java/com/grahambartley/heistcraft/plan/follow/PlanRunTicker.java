package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewNotices;
import com.grahambartley.heistcraft.crew.CrewPlan;
import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.plan.PlanText;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.HeistClock;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;

public final class PlanRunTicker {

  static final int WATCH_TICKS = 4;
  static final int SETTLE_TICKS = 20;

  private static final Identifier AFTER_VAULTS = Identifier.of(HeistCraft.MOD_ID, "after_vaults");

  private PlanRunTicker() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.addPhaseOrdering(Event.DEFAULT_PHASE, AFTER_VAULTS);
    ServerTickEvents.END_WORLD_TICK.register(AFTER_VAULTS, PlanRunTicker::tick);
    VaultEvents.EMERALDS_TAKEN.register(PlanRunTicker::took);
    VaultEvents.ARMED.register(
        (world, site) -> {
          final DimensionKey key = DimensionKey.of(world, site);
          PlanRuns.of(world.getServer()).change(book -> book.forget(key));
          Crews.of(world.getServer()).dropPlans(key);
        });
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> {
          if (entity instanceof ServerPlayerEntity player && !keepsItems(player)) {
            lostTake(player);
          }
        });
  }

  private static boolean keepsItems(final ServerPlayerEntity player) {
    return player.getServerWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY);
  }

  private static void took(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final int emeralds) {
    crewOf(player)
        .ifPresent(
            crew ->
                PlanRuns.of(world.getServer())
                    .change(
                        book ->
                            book.update(
                                DimensionKey.of(world, site),
                                new PlanVisitor(crew.id(), player.getUuid()),
                                visit ->
                                    PlanPresence.inside(site, player)
                                        ? visit.taking(emeralds)
                                        : visit.left().taking(emeralds))));
  }

  private static void lostTake(final ServerPlayerEntity player) {
    PlanRuns.of(player.getServer())
        .change(
            book ->
                book.sites()
                    .forEach(
                        site ->
                            book.visitsTo(site).keySet().stream()
                                .filter(visitor -> visitor.player().equals(player.getUuid()))
                                .forEach(
                                    visitor -> book.update(site, visitor, PlanVisit::lostTake))));
  }

  private static Optional<Crew> crewOf(final ServerPlayerEntity player) {
    return Crews.of(player.getServer()).roster().crewOf(player.getUuid());
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % WATCH_TICKS != 0) {
      return;
    }
    final PlanRuns runs = PlanRuns.of(world.getServer());
    runs.change(book -> watch(world, book));
    if (world.getTime() % SETTLE_TICKS == 0) {
      runs.change(
          book -> {
            settle(world, book);
            pay(world, book);
          });
    }
  }

  private static void watch(final ServerWorld world, final PlanRunBook book) {
    for (final DimensionKey key : sitesIn(world, book)) {
      VaultSites.of(world)
          .byKey(key.key())
          .ifPresentOrElse(site -> markLeavers(world, book, key, site), () -> book.forget(key));
    }
    for (final ServerPlayerEntity player : world.getPlayers()) {
      crewOf(player)
          .ifPresent(
              crew ->
                  crew.plans().values().stream()
                      .filter(plan -> plan.site().dimension().equals(world.getRegistryKey()))
                      .forEach(
                          plan ->
                              VaultSites.of(world)
                                  .byKey(plan.site().key())
                                  .filter(site -> site.runs() == plan.run())
                                  .ifPresent(
                                      site ->
                                          observe(
                                              world,
                                              book,
                                              site,
                                              new PlanVisitor(crew.id(), player.getUuid()),
                                              player))));
    }
    forgetCasing(world, book);
  }

  private static void forgetCasing(final ServerWorld world, final PlanRunBook book) {
    final CrewRoster roster = Crews.of(world.getServer()).roster();
    for (final DimensionKey key : sitesIn(world, book)) {
      VaultSites.of(world)
          .byKey(key.key())
          .ifPresent(
              site ->
                  crewsAt(book, roster, key)
                      .filter(crew -> !clockStarted(site, crew))
                      .forEach(crew -> book.forgetCasing(key, crew.id())));
    }
  }

  private static boolean clockStarted(final VaultSite site, final Crew crew) {
    return crew.members().stream().anyMatch(member -> site.run().clockOf(member).isPresent());
  }

  private static Stream<Crew> crewsAt(
      final PlanRunBook book, final CrewRoster roster, final DimensionKey key) {
    return book.visitsTo(key).keySet().stream()
        .map(PlanVisitor::crew)
        .distinct()
        .map(roster::byId)
        .flatMap(Optional::stream);
  }

  private static List<DimensionKey> sitesIn(final ServerWorld world, final PlanRunBook book) {
    return book.sites().stream()
        .filter(key -> key.dimension().equals(world.getRegistryKey()))
        .toList();
  }

  private static void markLeavers(
      final ServerWorld world,
      final PlanRunBook book,
      final DimensionKey key,
      final VaultSite site) {
    book.visitsTo(key)
        .forEach(
            (visitor, visit) ->
                book.update(
                    key,
                    visitor,
                    seen -> PlanPresence.whereNow(world, site, visitor.player(), seen)));
  }

  private static void observe(
      final ServerWorld world,
      final PlanRunBook book,
      final VaultSite site,
      final PlanVisitor visitor,
      final ServerPlayerEntity player) {
    final DimensionKey key = DimensionKey.of(world, site);
    if (!site.contains(player.getBlockPos())) {
      book.seenOutside(key, visitor);
      return;
    }
    if (!PlanPresence.inside(site, player)) {
      return;
    }
    final Optional<VaultWay> beside = PlanPresence.wayBeside(world, site, player);
    final boolean outOfDoors = PlanPresence.outOfDoors(world, site, player.getBlockPos());
    final boolean atTheVault = site.warded(player.getBlockPos());
    book.enter(key, visitor);
    book.update(
        key,
        visitor,
        visit -> {
          final PlanVisit walked = visit.walkedOn(beside, outOfDoors);
          return atTheVault ? walked.reachedTheVault() : walked;
        });
  }

  private static void settle(final ServerWorld world, final PlanRunBook book) {
    final CrewRoster roster = Crews.of(world.getServer()).roster();
    for (final DimensionKey key : sitesIn(world, book)) {
      crewsAt(book, roster, key)
          .forEach(
              crew ->
                  crew.planFor(key)
                      .ifPresent(
                          plan -> {
                            tellWhoIsMissing(world, book, key, crew);
                            book.settle(key, crew)
                                .ifPresent(visits -> judge(world, book, crew, plan, visits));
                          }));
    }
  }

  private static void tellWhoIsMissing(
      final ServerWorld world, final PlanRunBook book, final DimensionKey site, final Crew crew) {
    final Set<UUID> missing = book.newlyMissing(site, crew);
    if (!missing.isEmpty() && ServerConfigHolder.current().heists().planBonus() > 0) {
      CrewNotices.announce(
          world.getServer(),
          crew,
          PlanText.missing(
              crew.members().stream()
                  .filter(missing::contains)
                  .map(member -> CrewViews.nameOf(world.getServer(), member))
                  .toList()));
    }
  }

  private static void judge(
      final ServerWorld world,
      final PlanRunBook book,
      final Crew crew,
      final CrewPlan plan,
      final Map<UUID, PlanVisit> visits) {
    final int percent = ServerConfigHolder.current().heists().planBonus();
    if (percent == 0) {
      return;
    }
    final PlanVerdict verdict =
        PlanVerdict.of(
            plan.choices(),
            visits.values(),
            anyClock(world, plan, visits.keySet(), HeistClock::alarmed),
            anyClock(world, plan, visits.keySet(), HeistClock::coverBlown));
    for (final UUID member : crew.members()) {
      final int bonus =
          verdict == PlanVerdict.FOLLOWED
              ? book.reward(plan.site(), member, visits.get(member).emeralds(), percent)
              : 0;
      if (bonus == 0
          && world.getServer().getPlayerManager().getPlayer(member)
              instanceof ServerPlayerEntity online) {
        online.sendMessage(PlanText.verdict(verdict), false);
      }
    }
  }

  private static boolean anyClock(
      final ServerWorld world,
      final CrewPlan plan,
      final Set<UUID> players,
      final Predicate<HeistClock> fact) {
    return VaultSites.of(world).byKey(plan.site().key()).stream()
        .anyMatch(
            site ->
                players.stream().map(site.run()::clockOf).flatMap(Optional::stream).anyMatch(fact));
  }

  private static void pay(final ServerWorld world, final PlanRunBook book) {
    for (final ServerPlayerEntity player : world.getPlayers(ServerPlayerEntity::isAlive)) {
      final int due = book.collect(player.getUuid());
      if (due > 0) {
        hand(player, due);
        player.sendMessage(PlanText.bonus(due), false);
      }
    }
  }

  private static void hand(final ServerPlayerEntity player, final int emeralds) {
    int left = emeralds;
    while (left > 0) {
      final ItemStack stack =
          new ItemStack(Items.EMERALD, Math.min(left, Items.EMERALD.getMaxCount()));
      left -= stack.getCount();
      StolenStamp.stampLoot(stack);
      player.getInventory().offerOrDrop(stack);
    }
  }
}
