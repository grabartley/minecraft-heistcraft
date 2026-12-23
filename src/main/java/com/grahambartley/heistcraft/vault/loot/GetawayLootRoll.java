package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class GetawayLootRoll {

  private static final long SALT = 0x369DEA0F31A53F85L;

  private GetawayLootRoll() {}

  public static List<ItemStack> roll(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final int percent,
      final int extraRolls) {
    final List<ItemStack> rolled =
        world
            .getServer()
            .getReloadableRegistries()
            .getLootTable(VaultTables.getawayFor(site.type()))
            .generateLoot(
                VaultLootContexts.getaway(world, player, percent, extraRolls),
                ShareSeed.of(site.key(), site.runs(), SALT, player.getUuid()));
    rolled.forEach(StolenStamp::stampLoot);
    return rolled;
  }
}
