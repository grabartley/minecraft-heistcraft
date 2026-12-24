package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class VaultLootRoll {

  private static final String TABLE_PREFIX = "chests/vault_";
  public static final RegistryKey<LootTable> LOCKER_TABLE =
      RegistryKey.of(
          RegistryKeys.LOOT_TABLE, Identifier.of(HeistCraft.MOD_ID, "gameplay/vault_locker"));

  public static final RegistryKey<LootTable> CREW_TABLE =
      RegistryKey.of(
          RegistryKeys.LOOT_TABLE, Identifier.of(HeistCraft.MOD_ID, "gameplay/vault_crew"));

  private VaultLootRoll() {}

  public static RegistryKey<LootTable> tableFor(final LockMetal metal) {
    return RegistryKey.of(
        RegistryKeys.LOOT_TABLE, Identifier.of(HeistCraft.MOD_ID, TABLE_PREFIX + metal.metal()));
  }

  public static List<ItemStack> roll(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player,
      final UUID owner,
      final int percent) {
    final LootTable table =
        world
            .getServer()
            .getReloadableRegistries()
            .getLootTable(
                switch (kind) {
                  case LOCKER -> LOCKER_TABLE;
                  case CREW -> CREW_TABLE;
                  case ORDINARY, TOP, BONUS, RESCUE ->
                      tableFor(BoxLevels.metalAt(world, site, box));
                });
    final List<ItemStack> rolled =
        new ArrayList<>(
            table.generateLoot(
                VaultLootContexts.box(
                    world,
                    Vec3d.ofCenter(box),
                    player,
                    percent,
                    VaultTypes.of(world, site.type()).boxRolls()),
                ShareSeed.of(site.key(), site.runs(), box.asLong(), owner)));
    rolled.forEach(StolenStamp::stampLoot);
    return rolled;
  }
}
