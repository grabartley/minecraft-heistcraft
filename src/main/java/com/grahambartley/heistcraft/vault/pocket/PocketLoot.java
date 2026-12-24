package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.loot.ShareSeed;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import java.util.UUID;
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

public final class PocketLoot {

  public static final RegistryKey<LootTable> TABLE =
      RegistryKey.of(
          RegistryKeys.LOOT_TABLE, Identifier.of(HeistCraft.MOD_ID, "gameplay/pickpocket"));

  private PocketLoot() {}

  public static List<ItemStack> roll(final ServerPlayerEntity thief, final long seed) {
    final ServerWorld world = thief.getServerWorld();
    return world
        .getServer()
        .getReloadableRegistries()
        .getLootTable(TABLE)
        .generateLoot(
            new LootContextParameterSet.Builder(world)
                .add(LootContextParameters.ORIGIN, thief.getPos())
                .add(LootContextParameters.THIS_ENTITY, thief)
                .build(LootContextTypes.GIFT),
            seed);
  }

  static long seed(final VaultSite site, final CountingOrderEntity guard, final UUID thief) {
    return seed(site.key(), site.runs(), guard.getUuid(), thief);
  }

  static long seed(final long site, final int run, final UUID guard, final UUID thief) {
    return ShareSeed.of(site, run, ShareSeed.of(site, run, 0L, guard), thief);
  }
}
