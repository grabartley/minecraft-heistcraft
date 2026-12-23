package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewPlan;
import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.plan.PlanText;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.disguise.CoverLedger;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class PlanRunTicker {

  static final int WATCH_TICKS = 4;
  static final int SETTLE_TICKS = 20;

  private PlanRunTicker() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(PlanRunTicker::tick);
    VaultEvents.EMERALDS_TAKEN.register(
        (world, site, player, emeralds) ->
            PlanRuns.of(world.getServer())
                .change(
                    book ->
                        book.update(
                            DimensionKey.of(world, site),
                            player.getUuid(),
                            visit -> visit.taking(emeralds))));
    VaultEvents.ARMED.register(
        (world, site) ->
            PlanRuns.of(world.getServer())
                .change(book -> book.forget(DimensionKey.of(world, site))));
    ServerLivingEntityEvents.AFTER_DEATH.register(
        (entity, source) -> {
          if (entity instanceof ServerPlayerEntity player) {
            lostTake(player);
          }
        });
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
    final CrewRoster roster = Crews.of(world.getServer()).roster();
    for (final DimensionKey key : book.sites()) {
      if (key.dimension().equals(world.getRegistryKey())) {
        VaultSites.of(world)
            .byKey(key.key())
            .ifPresentOrElse(site -> markLeavers(world, book, key, site), () -> book.forget(key));
      }
    }
    for (final ServerPlayerEntity player : world.getPlayers()) {
      roster
          .crewOf(player.getUuid())
          .ifPresent(
              crew ->
                  crew.plans().values().stream()
                      .filter(plan -> plan.site().dimension().equals(world.getRegistryKey()))
                      .forEach(plan -> observe(world, book, crew, plan, player)));
    }
  }

  private static void markLeavers(
      final ServerWorld world,
      final PlanRunBook book,
      final DimensionKey key,
      final VaultSite site) {
    book.visitsTo(key)
        .forEach(
            (player, visit) -> {
              if (visit.inside() && !PlanPresence.inside(world, site, player)) {
                book.update(key, player, current -> current.withInside(false));
              }
            });
  }

  private static void observe(
      final ServerWorld world,
      final PlanRunBook book,
      final Crew crew,
      final CrewPlan plan,
      final ServerPlayerEntity player) {
    final Optional<VaultSite> found =
        VaultSites.of(world)
            .byKey(plan.site().key())
            .filter(site -> site.runs() == plan.run())
            .filter(site -> PlanPresence.inside(site, player));
    if (found.isEmpty()) {
      return;
    }
    final VaultSite site = found.get();
    final UUID id = player.getUuid();
    book.enter(plan.site(), crew.id(), id);
    final boolean alarm = site.run().band().atLeast(HeatBand.ALARM);
    final boolean blown = CoverLedger.of(world).burned(site.key(), id);
    book.update(plan.site(), id, visit -> visit.seeing(alarm, blown));
    if (book.visit(plan.site(), id).flatMap(PlanVisit::wayIn).isEmpty()) {
      final Optional<VaultWay> way = PlanPresence.wayBeside(world, site, player);
      way.ifPresent(by -> book.update(plan.site(), id, visit -> visit.cameInBy(by)));
    }
  }

  private static void settle(final ServerWorld world, final PlanRunBook book) {
    final CrewRoster roster = Crews.of(world.getServer()).roster();
    for (final DimensionKey key : book.sites()) {
      if (!key.dimension().equals(world.getRegistryKey())) {
        continue;
      }
      book.visitsTo(key).values().stream()
          .map(PlanVisit::crew)
          .distinct()
          .map(roster::byId)
          .flatMap(Optional::stream)
          .forEach(
              crew ->
                  crew.planFor(key)
                      .ifPresent(
                          plan ->
                              book.settle(key, crew)
                                  .ifPresent(visits -> judge(world, book, plan, visits))));
    }
  }

  private static void judge(
      final ServerWorld world,
      final PlanRunBook book,
      final CrewPlan plan,
      final Map<UUID, PlanVisit> visits) {
    final PlanVerdict verdict = PlanVerdict.of(plan.choices(), visits.values());
    final int percent = ServerConfigHolder.current().heists().planBonus();
    visits.forEach(
        (member, visit) -> {
          final int bonus =
              verdict == PlanVerdict.FOLLOWED ? PlanVerdict.bonusOn(visit.emeralds(), percent) : 0;
          book.owe(member, bonus);
          final ServerPlayerEntity online = world.getServer().getPlayerManager().getPlayer(member);
          if (bonus == 0 && online != null) {
            online.sendMessage(PlanText.verdict(verdict), false);
          }
        });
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

  private static void lostTake(final ServerPlayerEntity player) {
    PlanRuns.of(player.getServerWorld().getServer())
        .change(
            book ->
                book.sites()
                    .forEach(
                        site ->
                            book.visit(site, player.getUuid())
                                .filter(PlanVisit::inside)
                                .ifPresent(
                                    visit ->
                                        book.update(
                                            site, player.getUuid(), PlanVisit::withoutTake))));
  }
}
