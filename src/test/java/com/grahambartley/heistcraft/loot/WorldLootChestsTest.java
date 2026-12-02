package com.grahambartley.heistcraft.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.loot.LootTables;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class WorldLootChestsTest {

  private static final int CHEST_TABLES = 14;

  @Test
  @DisplayName("each chest table appears once")
  void eachTableOnce() {
    assertEquals(CHEST_TABLES, WorldLootChests.all().size());
    assertEquals(
        CHEST_TABLES,
        WorldLootChests.all().stream()
            .map(WorldLootChest::table)
            .collect(Collectors.toSet())
            .size());
  }

  @Test
  @DisplayName("a lock is a find rather than a filler: no chest passes one in four")
  void noChestIsGenerous() {
    assertTrue(WorldLootChests.all().stream().allMatch(chest -> chest.chance() <= 0.25f));
  }

  @Test
  @DisplayName("a chest finds its own entry, and an unlisted one finds nothing")
  void looksUpByTable() {
    assertTrue(WorldLootChests.of(LootTables.ANCIENT_CITY_CHEST).isPresent());
    assertEquals(Optional.empty(), WorldLootChests.of(LootTables.VILLAGE_WEAPONSMITH_CHEST));
    assertEquals(
        Set.of(WorldLootKind.LOCK, WorldLootKind.PICK),
        WorldLootChests.of(LootTables.SIMPLE_DUNGEON_CHEST).orElseThrow().entries().stream()
            .map(WorldLootEntry::kind)
            .collect(Collectors.toSet()));
  }
}
