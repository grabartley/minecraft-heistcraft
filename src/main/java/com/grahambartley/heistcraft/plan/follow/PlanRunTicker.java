package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class PlanRunTicker {

  static final int WATCH_TICKS = 4;

  private static final Identifier AFTER_VAULTS = Identifier.of(HeistCraft.MOD_ID, "after_vaults");

  private PlanRunTicker() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.addPhaseOrdering(Event.DEFAULT_PHASE, AFTER_VAULTS);
    ServerTickEvents.END_WORLD_TICK.register(AFTER_VAULTS, PlanRunTicker::tick);
    PlanBonus.register();
    VaultEvents.EMERALDS_TAKEN.register(PlanRunTicker::took);
    VaultEvents.ARMED.register(
        (world, site) -> {
          final DimensionKey key = DimensionKey.of(world, site);
          PlanRuns.of(world.getServer()).change(book -> book.forget(key));
          Crews.of(world.getServer()).dropPlans(key);
        });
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

  private static Optional<Crew> crewOf(final ServerPlayerEntity player) {
    return Crews.of(player.getServer()).roster().crewOf(player.getUuid());
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % WATCH_TICKS != 0) {
      return;
    }
    PlanRuns.of(world.getServer()).change(book -> watch(world, book));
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
}
