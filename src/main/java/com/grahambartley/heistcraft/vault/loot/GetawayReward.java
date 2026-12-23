package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class GetawayReward {

  private static final int NO_EXTRA_ROLLS = 0;

  private GetawayReward() {}

  public static void register() {
    VaultEvents.LEFT.register(GetawayReward::onLeft);
  }

  private static void onLeft(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final VaultSites sites = VaultSites.of(world);
    final VaultRun run = sites.latest(site).run();
    final UUID id = player.getUuid();
    final boolean gotAway = player.isAlive() && !player.isRemoved() && !VaultWards.isExempt(player);
    if (!gotAway || !run.awaitsGetaway(id)) {
      return;
    }
    sites.updateRun(
        site.key(), current -> current.withoutGetaway(id).withClockStopped(id, world.getTime()));
    if (run.owesGetaway(id)) {
      pay(world, site, player, run);
    }
    VaultEvents.GOT_AWAY.invoker().onPlayerAtSite(world, sites.latest(site), player);
  }

  private static void pay(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final VaultRun run) {
    final List<ItemStack> haul =
        GetawayLootRoll.roll(
            world, site, player, CrewTake.of(run, player).percent(), NO_EXTRA_ROLLS);
    final int emeralds = StolenStamp.emeraldsIn(haul);
    haul.forEach(stack -> player.getInventory().offerOrDrop(stack));
    if (emeralds > 0) {
      VaultEvents.EMERALDS_TAKEN.invoker().onEmeraldsTaken(world, site, player, emeralds);
    }
    GetawayCelebration.celebrate(world, player);
  }
}
