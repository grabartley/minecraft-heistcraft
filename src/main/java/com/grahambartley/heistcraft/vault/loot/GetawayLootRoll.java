package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

public final class GetawayLootRoll {

  public static final RegistryKey<LootTable> TABLE =
      RegistryKey.of(
          RegistryKeys.LOOT_TABLE, Identifier.of(HeistCraft.MOD_ID, "gameplay/vault_getaway"));

  private GetawayLootRoll() {}

  public static List<ItemStack> roll(
      final ServerWorld world,
      final ServerPlayerEntity player,
      final boolean cleanRun,
      final int percent) {
    final LootTable table = world.getServer().getReloadableRegistries().getLootTable(TABLE);
    final List<ItemStack> rolled =
        table.generateLoot(
            VaultLootContexts.shared(
                world,
                player.getPos(),
                player,
                GetawayRules.luck(player.getLuck(), cleanRun),
                percent));
    rolled.forEach(StolenStamp::stampLoot);
    return rolled;
  }
}
