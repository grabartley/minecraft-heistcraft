package com.grahambartley.heistcraft.plan.follow;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewPlan;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.plan.PlanText;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.result.BonusKind;
import com.grahambartley.heistcraft.vault.result.HeistBonus;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.HeistClock;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public final class PlanBonus {

  private PlanBonus() {}

  static void register() {
    VaultEvents.BONUSES.register(PlanBonus::offer);
    VaultEvents.GOT_AWAY.register(PlanBonus::tell);
  }

  private static void offer(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final HeistResult result,
      final Consumer<HeistBonus> bonuses) {
    judge(world, site, player)
        .filter(judged -> judged.verdict() == PlanVerdict.FOLLOWED)
        .ifPresent(
            judged -> bonuses.accept(HeistBonus.on(judged.take(), BonusKind.PLAN, percent())));
  }

  private static void tell(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final HeistResult result) {
    judge(world, site, player)
        .ifPresent(judged -> player.sendMessage(line(world, judged, result), false));
    settle(world, site, player);
  }

  private static void settle(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final DimensionKey key = DimensionKey.of(world, site);
    Crews.of(world.getServer())
        .roster()
        .crewOf(player.getUuid())
        .map(crew -> new PlanVisitor(crew.id(), player.getUuid()))
        .ifPresent(
            visitor ->
                PlanRuns.of(world.getServer())
                    .change(book -> book.update(key, visitor, PlanVisit::paidOut)));
  }

  private static Text line(final ServerWorld world, final Judged judged, final HeistResult result) {
    final int paid = result.bonus(BonusKind.PLAN).map(HeistBonus::emeralds).orElse(0);
    return paid > 0
        ? PlanText.bonus(paid)
        : PlanText.verdict(
            judged.verdict(),
            judged.missing().stream()
                .map(member -> CrewViews.nameOf(world.getServer(), member))
                .toList());
  }

  private static Optional<Judged> judge(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    if (percent() == 0) {
      return Optional.empty();
    }
    final DimensionKey key = DimensionKey.of(world, site);
    return Crews.of(world.getServer())
        .roster()
        .crewOf(player.getUuid())
        .flatMap(
            crew ->
                crew.planFor(key)
                    .filter(plan -> plan.run() == site.runs())
                    .map(plan -> judged(world, site, player, crew, plan)));
  }

  private static Judged judged(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final Crew crew,
      final CrewPlan plan) {
    final DimensionKey key = DimensionKey.of(world, site);
    final PlanRunBook book = PlanRuns.of(world.getServer()).book();
    final Set<UUID> notBeenIn = book.notBeenIn(key, crew);
    final Set<UUID> visitors = book.visitors(key, crew.id());
    final List<UUID> missing = crew.members().stream().filter(notBeenIn::contains).toList();
    return new Judged(
        PlanVerdict.of(
            plan.choices(),
            book.visitsBeenIn(key, crew.id()),
            anyClock(site, visitors, HeistClock::alarmed),
            anyClock(site, visitors, HeistClock::coverBlown),
            !missing.isEmpty()),
        missing,
        book.visit(key, new PlanVisitor(crew.id(), player.getUuid()))
            .map(PlanVisit::take)
            .orElse(0));
  }

  private static boolean anyClock(
      final VaultSite site, final Set<UUID> players, final Predicate<HeistClock> fact) {
    return players.stream().map(site.run()::clockOf).flatMap(Optional::stream).anyMatch(fact);
  }

  private static int percent() {
    return ServerConfigHolder.current().heists().planBonus();
  }

  private record Judged(PlanVerdict verdict, List<UUID> missing, int take) {}
}
