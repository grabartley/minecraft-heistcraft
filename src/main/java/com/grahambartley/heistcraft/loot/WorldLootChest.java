package com.grahambartley.heistcraft.loot;

import java.util.List;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.RegistryKey;

public record WorldLootChest(
    RegistryKey<LootTable> table, float chance, List<WorldLootEntry> entries) {

  public WorldLootChest {
    if (chance <= 0.0f || chance > 1.0f) {
      throw new IllegalArgumentException("A chest rolls with a chance above 0 and up to 1");
    }
    entries = List.copyOf(entries);
    if (entries.isEmpty()) {
      throw new IllegalArgumentException("A chest needs something to add");
    }
  }
}
