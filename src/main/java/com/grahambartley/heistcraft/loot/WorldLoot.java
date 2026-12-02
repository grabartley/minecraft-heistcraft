package com.grahambartley.heistcraft.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.entry.AlternativeEntry;
import net.minecraft.loot.entry.EmptyEntry;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.entry.LootPoolEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.RegistryKey;

public final class WorldLoot {

  private WorldLoot() {}

  public static void register() {
    LootTableEvents.MODIFY.register(
        (key, tableBuilder, source, registries) -> modify(key, tableBuilder));
  }

  public static void modify(final RegistryKey<LootTable> table, final LootTable.Builder builder) {
    WorldLootChests.of(table).ifPresent(chest -> builder.pool(poolFor(chest)));
  }

  private static LootPool.Builder poolFor(final WorldLootChest chest) {
    final LootPool.Builder pool =
        LootPool.builder()
            .rolls(ConstantLootNumberProvider.create(1.0f))
            .conditionally(() -> new WorldLootChanceCondition(chest.chance()));
    chest.entries().forEach(entry -> pool.with(entryFor(entry)));
    return pool;
  }

  private static LootPoolEntry.Builder<?> entryFor(final WorldLootEntry entry) {
    return AlternativeEntry.builder(
        ItemEntry.builder(entry.item().get())
            .weight(entry.weight())
            .conditionally(() -> new WorldLootKindCondition(entry.kind())),
        EmptyEntry.builder().weight(entry.weight()));
  }
}
