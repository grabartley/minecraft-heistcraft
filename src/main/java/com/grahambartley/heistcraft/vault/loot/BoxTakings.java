package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class BoxTakings {

  private static final long TICKS_PER_DAY = 24000L;

  private BoxTakings() {}

  static void taken(
      final ServerWorld world,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player) {
    if (kind == DepositBoxKind.RESCUE || VaultWards.isExempt(player)) {
      return;
    }
    final VaultSites sites = VaultSites.of(world);
    final Optional<VaultSite> found = sites.at(box).filter(site -> !site.run().retired());
    if (found.isEmpty()) {
      return;
    }
    final VaultSite before = found.get();
    final UUID id = player.getUuid();
    final BoxTakeRules rules =
        BoxTakeRules.of(kind, before.run().band(), before.run().boxesLootedBy(id));
    sites.updateRun(before.key(), run -> recorded(run, id, rules, world));
    HeistWatchers.committed(player, before, crimeOf(rules));
    VaultEvents.BOX_TAKEN
        .invoker()
        .onBoxTaken(world, sites.byKey(before.key()).orElseThrow(), player, box, rules.topPrize());
  }

  static Crime crimeOf(final BoxTakeRules rules) {
    if (rules.topPrize()) {
      return Crime.TOP_PRIZE;
    }
    return rules.extraBox() ? Crime.EXTRA_BOX : Crime.LOOTED;
  }

  private static VaultRun recorded(
      final VaultRun run, final UUID id, final BoxTakeRules rules, final ServerWorld world) {
    final VaultRun robbed =
        run.withShare(id).withBoxLooted(id).withLastRobbedDay(world.getTimeOfDay() / TICKS_PER_DAY);
    final VaultRun prized = rules.topPrize() ? robbed.withGetawayOwed(id) : robbed;
    return rules.cleanRun() ? prized.withCleanRun(id) : prized;
  }
}
