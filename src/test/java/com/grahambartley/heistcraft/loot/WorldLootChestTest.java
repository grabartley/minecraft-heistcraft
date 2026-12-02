package com.grahambartley.heistcraft.loot;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.loot.LootTables;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WorldLootChestTest {

  private static final WorldLootEntry ENTRY =
      new WorldLootEntry(() -> (Item) null, WorldLootKind.PICK, 1);

  @ParameterizedTest
  @ValueSource(floats = {0.0f, -0.1f, 1.1f})
  @DisplayName("a chance outside 0 to 1 is a mistake in the catalogue")
  void refusesAnImpossibleChance(final float chance) {
    assertThrows(
        IllegalArgumentException.class,
        () -> new WorldLootChest(LootTables.SIMPLE_DUNGEON_CHEST, chance, List.of(ENTRY)));
  }

  @Test
  @DisplayName("a chest with nothing to add is a mistake in the catalogue")
  void refusesAnEmptyChest() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new WorldLootChest(LootTables.SIMPLE_DUNGEON_CHEST, 0.1f, List.of()));
  }
}
