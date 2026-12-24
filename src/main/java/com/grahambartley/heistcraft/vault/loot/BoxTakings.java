package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.unique.UniqueLuck;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class BoxTakings {

  private BoxTakings() {}

  static void opened(
      final ServerWorld world,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player) {
    if (kind.fixture() != VaultFixture.DEPOSIT_BOX || VaultWards.isExempt(player)) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    sites
        .activeAt(box)
        .ifPresent(
            site ->
                sites.updateRun(
                    site.key(),
                    run -> run.withDeeds(player.getUuid(), HeistDeeds::withDepositBoxOpened)));
  }

  static void taken(
      final ServerWorld world,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player) {
    if (kind == DepositBoxKind.RESCUE || VaultWards.isExempt(player)) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    final Optional<VaultSite> found = sites.activeAt(box);
    if (found.isEmpty()) {
      return;
    }
    final VaultSite before = found.get();
    final UUID id = player.getUuid();
    final BoxTakeRules rules =
        BoxTakeRules.of(kind, before.run().band(), before.run().boxesLootedBy(id));
    sites.updateRun(before.key(), run -> searched(recorded(run, id, rules), id, box, kind));
    crimesOf(rules).forEach(crime -> HeistWatchers.committed(player, before, crime));
    VaultEvents.BOX_TAKEN
        .invoker()
        .onBoxTaken(world, sites.byKey(before.key()).orElseThrow(), player, box, rules.topPrize());
  }

  static void foundEmpty(
      final ServerWorld world,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player) {
    if (!VaultWards.isExempt(player)) {
      final VaultSites sites = VaultSites.of(world);
      sites
          .activeAt(box)
          .ifPresent(
              site ->
                  sites.updateRun(site.key(), run -> searched(run, player.getUuid(), box, kind)));
    }
  }

  static void prizeTaken(
      final ServerWorld world,
      final DepositBoxBlockEntity chest,
      final UUID owner,
      final ServerPlayerEntity player) {
    if (VaultWards.isExempt(player)) {
      return;
    }
    VaultSites.of(world)
        .activeAt(chest.getPos())
        .ifPresent(
            site ->
                chest
                    .claimPrize(owner)
                    .ifPresent(
                        prize ->
                            UniqueLuck.prizeTaken(
                                player, site.type(), prize.unique().isPresent())));
  }

  static void uniquesTaken(
      final ServerWorld world,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player,
      final Set<Identifier> uniques) {
    if (uniques.isEmpty() || kind == DepositBoxKind.RESCUE || VaultWards.isExempt(player)) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    sites
        .activeAt(box)
        .ifPresent(
            site ->
                sites.updateRun(
                    site.key(),
                    run -> run.withDeeds(player.getUuid(), deeds -> deeds.withUniques(uniques))));
  }

  static void emeraldsTaken(
      final ServerWorld world,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player,
      final int emeralds) {
    if (emeralds <= 0 || kind == DepositBoxKind.RESCUE || VaultWards.isExempt(player)) {
      return;
    }
    VaultSites.of(world)
        .activeAt(box)
        .ifPresent(
            site ->
                VaultEvents.EMERALDS_TAKEN
                    .invoker()
                    .onEmeraldsTaken(world, site, player, emeralds));
  }

  static List<Crime> crimesOf(final BoxTakeRules rules) {
    if (!rules.extraBox() && !rules.topPrize()) {
      return List.of(Crime.LOOTED);
    }
    final List<Crime> crimes = new ArrayList<>();
    if (rules.extraBox()) {
      crimes.add(Crime.EXTRA_BOX);
    }
    if (rules.topPrize()) {
      crimes.add(Crime.TOP_PRIZE);
    }
    return List.copyOf(crimes);
  }

  static VaultRun searched(
      final VaultRun run, final UUID id, final BlockPos box, final DepositBoxKind kind) {
    return kind.countsTowardAllTheLoot() ? run.withDeeds(id, deeds -> deeds.withBox(box)) : run;
  }

  private static VaultRun recorded(final VaultRun run, final UUID id, final BoxTakeRules rules) {
    final VaultRun robbed = run.withShare(id).withBoxLooted(id);
    final VaultRun prized = rules.topPrize() ? robbed.withGetawayOwed(id) : robbed;
    return rules.quietPrize() ? prized.withQuietPrize(id) : prized;
  }
}
