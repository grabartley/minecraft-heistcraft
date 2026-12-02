package com.grahambartley.heistcraft.loot;

import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.registry.RegistryKey;

public final class WorldLootChests {

  private static final float DUNGEON_CHANCE = 0.20f;
  private static final float MINESHAFT_CHANCE = 0.10f;
  private static final float DESERT_TEMPLE_CHANCE = 0.20f;
  private static final float JUNGLE_TEMPLE_CHANCE = 0.25f;
  private static final float STRONGHOLD_CHANCE = 0.15f;
  private static final float OUTPOST_CHANCE = 0.20f;
  private static final float MANSION_CHANCE = 0.15f;
  private static final float BASTION_TREASURE_CHANCE = 0.20f;
  private static final float BASTION_CHANCE = 0.06f;
  private static final float ANCIENT_CITY_CHANCE = 0.15f;

  private static final WorldLootEntry PICKS_OFTEN = pick(3);
  private static final WorldLootEntry PICKS = pick(2);
  private static final List<WorldLootEntry> PICKS_AND_GOLD =
      List.of(PICKS_OFTEN, lock(LockMetal.GOLD, 1));
  private static final List<WorldLootEntry> PICKS_AND_COPPER =
      List.of(PICKS_OFTEN, lock(LockMetal.COPPER, 1));
  private static final List<WorldLootEntry> IRON_AND_KEYRING =
      List.of(lock(LockMetal.IRON, 2), keyring(1));
  private static final List<WorldLootEntry> DIAMOND = List.of(lock(LockMetal.DIAMOND, 1));
  private static final List<WorldLootEntry> DIAMOND_AND_PICKS =
      List.of(lock(LockMetal.DIAMOND, 1), PICKS);

  private static final List<WorldLootChest> ALL =
      Stream.of(
              chests(DUNGEON_CHANCE, PICKS_AND_GOLD, LootTables.SIMPLE_DUNGEON_CHEST),
              chests(MINESHAFT_CHANCE, PICKS_AND_GOLD, LootTables.ABANDONED_MINESHAFT_CHEST),
              chests(DESERT_TEMPLE_CHANCE, PICKS_AND_COPPER, LootTables.DESERT_PYRAMID_CHEST),
              chests(JUNGLE_TEMPLE_CHANCE, PICKS_AND_COPPER, LootTables.JUNGLE_TEMPLE_CHEST),
              chests(
                  STRONGHOLD_CHANCE,
                  IRON_AND_KEYRING,
                  LootTables.STRONGHOLD_CORRIDOR_CHEST,
                  LootTables.STRONGHOLD_CROSSING_CHEST,
                  LootTables.STRONGHOLD_LIBRARY_CHEST),
              chests(OUTPOST_CHANCE, IRON_AND_KEYRING, LootTables.PILLAGER_OUTPOST_CHEST),
              chests(MANSION_CHANCE, DIAMOND, LootTables.WOODLAND_MANSION_CHEST),
              chests(BASTION_TREASURE_CHANCE, DIAMOND, LootTables.BASTION_TREASURE_CHEST),
              chests(
                  BASTION_CHANCE,
                  DIAMOND,
                  LootTables.BASTION_BRIDGE_CHEST,
                  LootTables.BASTION_HOGLIN_STABLE_CHEST,
                  LootTables.BASTION_OTHER_CHEST),
              chests(ANCIENT_CITY_CHANCE, DIAMOND_AND_PICKS, LootTables.ANCIENT_CITY_CHEST))
          .flatMap(List::stream)
          .toList();

  private WorldLootChests() {}

  public static List<WorldLootChest> all() {
    return ALL;
  }

  public static Optional<WorldLootChest> of(final RegistryKey<LootTable> table) {
    return ALL.stream().filter(chest -> chest.table().equals(table)).findFirst();
  }

  @SafeVarargs
  private static List<WorldLootChest> chests(
      final float chance,
      final List<WorldLootEntry> entries,
      final RegistryKey<LootTable>... tables) {
    return Stream.of(tables).map(table -> new WorldLootChest(table, chance, entries)).toList();
  }

  private static WorldLootEntry lock(final LockMetal metal, final int weight) {
    return new WorldLootEntry(() -> LockItems.lock(metal), WorldLootKind.LOCK, weight);
  }

  private static WorldLootEntry keyring(final int weight) {
    return new WorldLootEntry(LockItems::keyring, WorldLootKind.LOCK, weight);
  }

  private static WorldLootEntry pick(final int weight) {
    return new WorldLootEntry(LockItems::lockpick, WorldLootKind.PICK, weight);
  }
}
