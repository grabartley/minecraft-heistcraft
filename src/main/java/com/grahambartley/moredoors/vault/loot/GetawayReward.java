package com.grahambartley.moredoors.vault.loot;

import com.grahambartley.moredoors.vault.VaultEvents;
import com.grahambartley.moredoors.vault.site.VaultRun;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class GetawayReward {

  private GetawayReward() {}

  public static void register() {
    VaultEvents.LEFT.register(GetawayReward::onLeft);
  }

  private static void onLeft(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final VaultSites sites = VaultSites.of(world);
    final VaultRun run = sites.byKey(site.key()).orElse(site).run();
    final UUID id = player.getUuid();
    if (!GetawayRules.pays(run, id, player.isAlive() && !player.isRemoved())) {
      return;
    }
    sites.updateRun(site.key(), current -> current.withGetawayPaid(id));
    GetawayLootRoll.roll(world, player, run.cleanRuns().contains(id))
        .forEach(stack -> player.getInventory().offerOrDrop(stack));
    GetawayCelebration.celebrate(world, player);
  }
}
