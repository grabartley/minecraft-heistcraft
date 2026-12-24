package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class RunExperience {

  private RunExperience() {}

  static void register() {
    VaultEvents.GOT_AWAY.register(
        (world, site, player, result) -> {
          pay(world, site, player, true);
          SkillNotices.holdForGetaway(player);
        });
    VaultEvents.LEFT.register(RunExperience::onLeft);
  }

  private static void onLeft(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final VaultRun run = VaultSites.of(world).latest(site).run();
    final UUID id = player.getUuid();
    final boolean died = !player.isAlive();
    if (VaultWards.isExempt(player) || !run.deedsOf(id).openedDepositBox()) {
      return;
    }
    if (died || !run.tookTopPrize(id)) {
      final int paid = pay(world, site, player, false);
      if (died) {
        SkillNotices.paidOnDeath(player, paid);
      }
    }
  }

  private static int pay(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final boolean succeeded) {
    final VaultSites sites = VaultSites.of(world);
    final UUID id = player.getUuid();
    final int before = sites.latest(site).run().deedsOf(id).skillExperience();
    final int full = VaultTypes.of(world, site.type()).skillExperience();
    final int after = before + RunShare.due(full, succeeded, before);
    final int paid = SkillExperience.payRest(player, before, after);
    if (paid > 0) {
      sites.updateRun(
          site.key(), run -> run.withDeeds(id, deeds -> deeds.withSkillExperience(after)));
    }
    return paid;
  }
}
