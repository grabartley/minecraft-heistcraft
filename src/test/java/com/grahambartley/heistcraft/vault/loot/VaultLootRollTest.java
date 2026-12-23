package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultLootRollTest {

  @Test
  @DisplayName("a prize roll is the same for the same run and box")
  void prizeSeedRepeats() {
    assertEquals(
        VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 64, 9)),
        VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 64, 9)));
  }

  @Test
  @DisplayName("each top box and each run rolls its own prize")
  void prizeSeedDiffers() {
    final long base = VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 64, 9));
    assertNotEquals(base, VaultLootRoll.prizeSeed(7L, 3L, 2, new BlockPos(1, 56, 9)));
    assertNotEquals(base, VaultLootRoll.prizeSeed(7L, 3L, 3, new BlockPos(1, 64, 9)));
    assertNotEquals(base, VaultLootRoll.prizeSeed(7L, 4L, 2, new BlockPos(1, 64, 9)));
  }
}
