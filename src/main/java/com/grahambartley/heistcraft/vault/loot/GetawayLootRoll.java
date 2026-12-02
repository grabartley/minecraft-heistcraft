package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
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
      final ServerWorld world, final ServerPlayerEntity player, final boolean cleanRun) {
    final LootTable table = world.getServer().getReloadableRegistries().getLootTable(TABLE);
    final LootContextParameterSet parameters =
        new LootContextParameterSet.Builder(world)
            .add(LootContextParameters.ORIGIN, player.getPos())
            .add(LootContextParameters.THIS_ENTITY, player)
            .luck(GetawayRules.luck(player.getLuck(), cleanRun))
            .build(LootContextTypes.GIFT);
    final List<ItemStack> rolled = table.generateLoot(parameters);
    rolled.forEach(StolenStamp::stampLoot);
    return rolled;
  }
}
