package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class VaultLootRoll {

  private static final String TABLE_PREFIX = "chests/vault_";
  private static final String PRIZE_PREFIX = "gameplay/vault_prize/";
  private static final long PRIZE_SALT = 0x5DEECE66DL;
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

  public static RegistryKey<LootTable> prizeFor(final RegistryKey<VaultType> type) {
    return RegistryKey.of(
        RegistryKeys.LOOT_TABLE,
        Identifier.of(type.getValue().getNamespace(), PRIZE_PREFIX + type.getValue().getPath()));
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
                VaultLootContexts.shared(
                    world, Vec3d.ofCenter(box), player, player.getLuck(), percent),
                ShareSeed.of(site.key(), site.runs(), box.asLong(), owner)));
    if (kind == DepositBoxKind.TOP) {
      rolled.addAll(prize(world, site, box, player));
    }
    rolled.forEach(StolenStamp::stampLoot);
    return rolled;
  }

  public static List<ItemStack> prize(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos box,
      final ServerPlayerEntity player) {
    return world
        .getServer()
        .getReloadableRegistries()
        .getLootTable(prizeFor(site.type()))
        .generateLoot(
            new LootContextParameterSet.Builder(world)
                .add(LootContextParameters.ORIGIN, Vec3d.ofCenter(box))
                .add(LootContextParameters.THIS_ENTITY, player)
                .build(LootContextTypes.CHEST),
            prizeSeed(world.getSeed(), site.key(), site.runs(), box));
  }

  static long prizeSeed(final long worldSeed, final long site, final int run, final BlockPos box) {
    return InteriorRoll.seed(worldSeed, site, run) ^ PRIZE_SALT ^ box.asLong();
  }
}
