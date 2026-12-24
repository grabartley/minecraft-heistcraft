package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.result.HeistBonus;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import net.minecraft.item.ItemStack;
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
    final VaultSite before = sites.latest(site);
    final UUID id = player.getUuid();
    final boolean gotAway = player.isAlive() && !player.isRemoved() && !VaultWards.isExempt(player);
    if (!gotAway || !before.run().awaitsGetaway(id)) {
      return;
    }
    final HeistResult judged = HeistResults.judge(world, before, player);
    sites.updateRun(
        site.key(), run -> run.withoutGetaway(id).withClockStopped(id, world.getTime()));
    if (before.run().owesGetaway(id)) {
      pay(world, before, player, judged.extraRolls());
    }
    final HeistResult result = HeistResults.withBonuses(world, sites.latest(site), player, judged);
    result.bonuses().stream().mapToInt(HeistBonus::emeralds).forEach(due -> hand(player, due));
    sites.updateRun(site.key(), run -> run.withDeeds(id, HeistDeeds::withEmeraldsSettled));
    VaultEvents.GOT_AWAY.invoker().onGotAway(world, sites.latest(site), player, result);
  }

  private static void pay(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final int extraRolls) {
    final List<ItemStack> haul =
        GetawayLootRoll.roll(
            world, site, player, CrewTake.of(site.run(), player).percent(), extraRolls);
    final int emeralds = StolenStamp.emeraldsIn(haul);
    haul.forEach(stack -> player.getInventory().offerOrDrop(stack));
    if (emeralds > 0) {
      VaultEvents.EMERALDS_TAKEN.invoker().onEmeraldsTaken(world, site, player, emeralds);
    }
    GetawayCelebration.celebrate(world, player);
  }

  private static void hand(final ServerPlayerEntity player, final int emeralds) {
    StolenStamp.stacksOf(emeralds).forEach(stack -> player.getInventory().offerOrDrop(stack));
  }
}
